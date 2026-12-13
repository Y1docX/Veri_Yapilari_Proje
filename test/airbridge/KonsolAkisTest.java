package airbridge;

import airbridge.datastructures.YolcuBagliListe.EklemeSonucu;
import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

// Konsol akislarini gercek surec olarak (airbridge.Main) gecici dizinde calistirir.
// Calistirma: javac -d out -sourcepath src test/airbridge/KonsolAkisTest.java && java -cp out airbridge.KonsolAkisTest
public class KonsolAkisTest {
    static int toplam = 0;
    static int gecen = 0;
    static int hataSayisi = 0;

    static final int ZAMAN_ASIMI_SANIYE = 20;

    // Ornek veri: TK100/TK200 ZAMANINDA, PC300 IPTAL
    static final String UCUSLAR =
            "TK100;TC-JRO;Turk Hava Yollari;IST - Istanbul;ESB - Ankara;10.12.2030;09:00;10:00;ZAMANINDA\n"
            + "TK200;TC-NBI;Pegasus;ESB - Ankara;ADB - Izmir;11.12.2030;12:00;13:00;ZAMANINDA\n"
            + "PC300;TC-JHK;AJet;ADB - Izmir;IST - Istanbul;12.12.2030;15:00;16:00;IPTAL\n";
    static final String TANIMLAR =
            "HAVAYOLU;Turk Hava Yollari\nHAVAYOLU;Pegasus\nHAVAYOLU;AJet\n"
            + "SEHIR;IST - Istanbul\nSEHIR;ESB - Ankara\nSEHIR;ADB - Izmir\n"
            + "UCAKID;TC-JRO\nUCAKID;TC-NBI\nUCAKID;TC-JHK\n"
            + "PIST;1;MUSAIT;YOK\nPIST;2;MUSAIT;YOK\n";

    record Sonuc(int cikis, String cikti) { }

    static void kontrol(String ad, boolean sonuc) {
        System.out.println((sonuc ? "GECTI  " : "KALDI  ") + ad);
        toplam++;
        if (sonuc) {
            gecen++;
        } else {
            hataSayisi++;
        }
    }

    static Path gecici() throws IOException {
        return Files.createTempDirectory("airbridge-test");
    }

    static void yaz(Path dizin, String ad, String icerik) throws IOException {
        Files.writeString(dizin.resolve(ad), icerik, StandardCharsets.UTF_8);
    }

    static String oku(Path dizin, String ad) throws IOException {
        Path dosya = dizin.resolve(ad);
        return Files.exists(dosya) ? Files.readString(dosya, StandardCharsets.UTF_8) : "";
    }

    // ornek veriyle dolu yeni calisma dizini
    static Path hazirla() throws IOException {
        Path dizin = gecici();
        yaz(dizin, "ucuslar.abg", UCUSLAR);
        yaz(dizin, "yolcular.abg", "");
        yaz(dizin, "tanimlar.abg", TANIMLAR);
        return dizin;
    }

    // test sureci de ayni sinif yolunu kullansin; goreli yollar cwd degisince bozulmasin diye mutlaklastirilir
    static String mutlakSinifYolu() {
        StringBuilder yol = new StringBuilder();
        for (String parca : System.getProperty("java.class.path").split(File.pathSeparator)) {
            if (yol.length() > 0) {
                yol.append(File.pathSeparator);
            }
            yol.append(Path.of(parca).toAbsolutePath());
        }
        return yol.toString();
    }

    static Sonuc calistir(Path dizin, byte[] girdi, String... jvmArgs) throws Exception {
        Path ioDizin = gecici();
        Path girdiDosyasi = ioDizin.resolve("girdi.bin");
        Path ciktiDosyasi = ioDizin.resolve("cikti.txt");
        Files.write(girdiDosyasi, girdi);

        String[] komut = new String[4 + jvmArgs.length];
        komut[0] = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        komut[1] = "-cp";
        komut[2] = mutlakSinifYolu();
        System.arraycopy(jvmArgs, 0, komut, 3, jvmArgs.length);
        komut[3 + jvmArgs.length] = "airbridge.Main";

        ProcessBuilder pb = new ProcessBuilder(komut);
        pb.directory(dizin.toFile());
        pb.redirectInput(girdiDosyasi.toFile());
        pb.redirectErrorStream(true);
        pb.redirectOutput(ciktiDosyasi.toFile());
        Process surec = pb.start();

        int cikis;
        if (surec.waitFor(ZAMAN_ASIMI_SANIYE, TimeUnit.SECONDS)) {
            cikis = surec.exitValue();
        } else {
            surec.destroyForcibly();
            cikis = -1;
        }
        String cikti = Files.readString(ciktiDosyasi, StandardCharsets.UTF_8);
        temizle(ioDizin);
        return new Sonuc(cikis, cikti);
    }

    static Sonuc calistir(Path dizin, String girdi) throws Exception {
        return calistir(dizin, girdi.getBytes(StandardCharsets.UTF_8));
    }

    static void temizle(Path dizin) throws IOException {
        if (!Files.exists(dizin)) {
            return;
        }
        try (var akis = Files.walk(dizin)) {
            akis.sorted(java.util.Comparator.reverseOrder()).forEach(yol -> yol.toFile().delete());
        }
    }

    // (a) + (b) girdi bitince yigin izi yok, cikis kodu 0
    static void girdiBitisiTesti() throws Exception {
        Path d = hazirla();
        Sonuc bos = calistir(d, "");
        kontrol("bos girdi: cikis kodu 0", bos.cikis() == 0);
        kontrol("bos girdi: yigin izi yok", !bos.cikti().contains("Exception") && !bos.cikti().contains("\tat "));
        kontrol("bos girdi: kapanis mesaji", bos.cikti().contains("Girdi bitti, program kapatiliyor."));

        Sonuc yarim = calistir(d, "1\n1\nTK9\n");
        kontrol("islem ortasinda EOF: cikis kodu 0", yarim.cikis() == 0);
        kontrol("islem ortasinda EOF: yigin izi yok", !yarim.cikti().contains("Exception"));
        kontrol("islem ortasinda EOF: kapanis mesaji", yarim.cikti().contains("Girdi bitti, program kapatiliyor."));

        Sonuc harfliSayi = calistir(d, "abc\n0\n");
        kontrol("harf girilince tekrar sorar, 0 ile cikar", harfliSayi.cikis() == 0
                && harfliSayi.cikti().contains("Lutfen gecerli bir sayi girin")
                && harfliSayi.cikti().contains("Program sonlandirildi"));
        temizle(d);
    }

    // acilis: 3 ucus listelenir, temiz veride uyari yok; bozuk satir varsa uyari + dosyada korunur
    static void acilisTesti() throws Exception {
        Path d = hazirla();
        Sonuc s = calistir(d, "1\n5\n0\n0\n");
        kontrol("acilista 3 ucus listelenir", s.cikti().contains("TK100") && s.cikti().contains("TK200")
                && s.cikti().contains("PC300"));
        kontrol("temiz veride UYARI yok", !s.cikti().contains("UYARI"));

        yaz(d, "ucuslar.abg", UCUSLAR + "bu satir bozuk\n");
        Sonuc bozuk = calistir(d, "1\n3\nTK100\n4\n0\n0\n");
        kontrol("bozuk satir: UYARI + korunuyor", bozuk.cikti().contains("UYARI")
                && bozuk.cikti().contains("silinmedi, dosyada korunuyor"));
        kontrol("bozuk satir ilk kayitta silinmedi", oku(d, "ucuslar.abg").contains("bu satir bozuk"));

        yaz(d, "ucuslar.abg", UCUSLAR);
        yaz(d, "kuyruk.abg", "TK100;KALKIS\n");
        Sonuc kuyrukluAcilis = calistir(d, "1\n5\n0\n0\n");
        kontrol("kuyruk.abg varken de 3 ucus listelenir", kuyrukluAcilis.cikti().contains("TK100") && !kuyrukluAcilis.cikti().contains("UYARI"));
        temizle(d);
    }

    // (c) yolcu ekleme mesajlari
    static void yolcuMesajTesti() throws Exception {
        Path d = hazirla();
        // kucuk harfli kod ucusAra ile bulunur
        Sonuc ilk = calistir(d, "3\n1\ntk100\n12345678901\nAli Veli\nBL-1001\n1A\n0\n");
        kontrol("yolcu eklendi mesaji", ilk.cikti().contains(EklemeSonucu.BASARILI.getMesaj()));
        kontrol("yolcular.abg'ye ucus kodu buyuk harfle yazildi", oku(d, "yolcular.abg").contains(";TK100"));

        Sonuc ayniTc = calistir(d, "3\n1\nTK100\n12345678901\nBaska Kisi\nBL-1002\n2B\n0\n");
        kontrol("ayni TC: YOLCU_ZATEN_VAR mesaji", ayniTc.cikti().contains(EklemeSonucu.YOLCU_ZATEN_VAR.getMesaj()));
        kontrol("ayni TC: koltuk dolu mesaji degil", !ayniTc.cikti().contains(EklemeSonucu.KOLTUK_DOLU.getMesaj()));

        Sonuc koltuk = calistir(d, "3\n1\nTK100\n10000000002\nX Y\nBL-1003\n99Z\n0\n");
        kontrol("gecersiz koltuk mesaji", koltuk.cikti().contains(EklemeSonucu.GECERSIZ_KOLTUK.getMesaj()));

        Sonuc dolu = calistir(d, "3\n1\nTK100\n10000000003\nZ Y\nBL-1004\n1a\n0\n");
        kontrol("dolu koltuk mesaji", dolu.cikti().contains(EklemeSonucu.KOLTUK_DOLU.getMesaj()));
        kontrol("yalniz ilk yolcu dosyada", oku(d, "yolcular.abg").split("\n").length == 1);

        Sonuc noktali = calistir(d, "3\n1\nTK100\n10000000004\nA;B\nBL-1005\n3C\n0\n");
        kontrol("';' iceren ad reddedilir", noktali.cikti().contains(EklemeSonucu.GECERSIZ_KARAKTER.getMesaj()));
        temizle(d);
    }

    // (d) hata veren ucus eklemede tanim sizmasi
    static void ucusEklemeTesti() throws Exception {
        Path d = hazirla();
        // ucak 1, havayolu 0 -> yeni "ZZZ Air", kalkis 1, varis 2, gecersiz tarih
        Sonuc bozuk = calistir(d, "1\n1\nTK555\n1\n0\nZZZ Air\n1\n2\n31.02.2030\n09:00\n10:00\n0\n");
        kontrol("bozuk tarih: Hata mesaji", bozuk.cikti().contains("Hata: Tarih GG.AA.YYYY"));
        kontrol("bozuk tarih: ucus dosyada yok", !oku(d, "ucuslar.abg").contains("TK555"));
        kontrol("bozuk tarih: ZZZ Air tanimlara sizmadi", !oku(d, "tanimlar.abg").contains("ZZZ Air"));

        // ayni giris gecerli tarihle: ucus ve yeni havayolu kaydedilir, saat normallesir
        Sonuc iyi = calistir(d, "1\n1\ntk556\n1\n0\nYYY Air\n1\n2\n8.12.2030\n9:30\n10:45\n0\n");
        kontrol("gecerli ucus eklendi mesaji", iyi.cikti().contains("Ucus basariyla eklendi"));
        kontrol("gecerli ucus normallesmis yazildi", oku(d, "ucuslar.abg").contains("TK556;TC-JRO;YYY Air;IST - Istanbul;ESB - Ankara;08.12.2030;09:30;10:45;ZAMANINDA"));
        kontrol("gecerli ucusta yeni havayolu tanimlara eklendi", oku(d, "tanimlar.abg").contains("YYY Air"));

        Sonuc ayni = calistir(d, "1\n1\nTK100\n1\n1\n1\n2\n10.12.2030\n09:00\n10:00\n0\n");
        kontrol("ayni kod: nedeni basilir", ayni.cikti().contains("Hata: Bu ucus kodu zaten kayitli."));

        Sonuc ertele = calistir(d, "1\n4\nTK100\n25:00\n10:00\n0\n");
        kontrol("gecersiz saatle erteleme nedeni basilir", ertele.cikti().contains("Saatler SS:DD"));
        Sonuc iptalErtele = calistir(d, "1\n4\nPC300\n10:00\n11:00\n0\n");
        kontrol("iptal ucus erteleme nedeni basilir", iptalErtele.cikti().contains("Iptal edilen ucus ertelenemez."));
        temizle(d);
    }

    // (e) kuyruk ve pist kurallari
    static void kuyrukVePistTesti() throws Exception {
        Path d = hazirla();
        Sonuc yok = calistir(d, "2\n3\n1\nXX999\n1\n0\n");
        kontrol("olmayan kod kuyruga eklenmez", yok.cikti().contains("Ucus bulunamadi")
                && !yok.cikti().contains("kuyruga eklendi") && !oku(d, "kuyruk.abg").contains("XX999"));

        Sonuc iptal = calistir(d, "2\n3\n1\nPC300\n1\n0\n");
        kontrol("iptal ucus kuyruga eklenmez", !iptal.cikti().contains("kuyruga eklendi")
                && !oku(d, "kuyruk.abg").contains("PC300"));

        Sonuc ekle = calistir(d, "2\n3\n1\ntk100\n1\n0\n");
        kontrol("gecerli ucus kuyruga eklenir", ekle.cikti().contains("TK100 kuyruga eklendi")
                && oku(d, "kuyruk.abg").contains("TK100;KALKIS"));

        Sonuc tekrar = calistir(d, "2\n3\n1\nTK100\n1\n0\n");
        kontrol("tekrar ekleme: zaten kuyrukta", tekrar.cikti().contains("zaten kuyrukta")
                && !tekrar.cikti().contains("kuyruga eklendi"));
        kontrol("tekrar ekleme: dosyada tek satir", oku(d, "kuyruk.abg").split("\n").length == 1);

        Path bos = hazirla();
        Sonuc izinYok = calistir(bos, "2\n6\n0\n");
        kontrol("bos kuyrukta 2->6 verildi yazmaz", !izinYok.cikti().contains("verildi")
                && izinYok.cikti().contains("Izin verilemedi"));

        Sonuc izin = calistir(d, "2\n6\n0\n");
        kontrol("dolu kuyrukta 2->6 verildi yazar", izin.cikti().contains("TK100 ucusuna Pist-1 verildi (KALKIS)"));

        Sonuc bosKod = calistir(bos, "2\n2\n1\n2\n\n0\n");
        kontrol("bos kodla pist dolu olmaz", !oku(bos, "tanimlar.abg").contains("DOLU;")
                && bosKod.cikti().contains("Ucus bulunamadi"));
        Sonuc olmayanKod = calistir(bos, "2\n2\n1\n2\nXX999\n0\n");
        kontrol("olmayan kodla pist dolu olmaz", !oku(bos, "tanimlar.abg").contains("DOLU;")
                && olmayanKod.cikti().contains("Ucus bulunamadi"));
        calistir(bos, "2\n2\n1\n2\ntk200\n0\n");
        kontrol("gecerli kodla pist dolu olur (buyuk harf kodla)", oku(bos, "tanimlar.abg").contains("PIST;1;DOLU;TK200"));
        temizle(d);
        temizle(bos);
    }

    // YOK kodlu ucak kuyruga alinmaz (pistte "YOK" bos pist demek) ve neden soylenir
    static void yokKoduTesti() throws Exception {
        Path d = hazirla();
        yaz(d, "ucuslar.abg", UCUSLAR + "YOK;TC-JRO;AJet;IST - Istanbul;ESB - Ankara;13.12.2030;08:00;09:00;ZAMANINDA\n");
        Sonuc s = calistir(d, "2\n3\n1\nYOK\n1\n0\n");
        kontrol("YOK kodlu ucus kuyruga eklenmez", !s.cikti().contains("kuyruga eklendi") && !oku(d, "kuyruk.abg").contains("YOK"));
        kontrol("YOK kodu icin neden soylenir", s.cikti().contains("YOK") && s.cikti().contains("bos pist"));
        temizle(d);
    }

    // ucus silme ve iptal: kuyruk ve pist temizlenir
    static void silmeIptalTesti() throws Exception {
        Path d = hazirla();
        // hem kuyrukta hem pistte olan ucak elle yazilamaz (konsol kuyruktan cikarir): dosyayla kurulur
        yaz(d, "tanimlar.abg", TANIMLAR.replace("PIST;1;MUSAIT;YOK", "PIST;1;DOLU;TK200"));
        yaz(d, "kuyruk.abg", "TK100;KALKIS\nTK200;INIS\n");
        kontrol("hazirlik: kuyrukta TK100 ve TK200, pist-1 dolu", oku(d, "kuyruk.abg").contains("TK100")
                && oku(d, "kuyruk.abg").contains("TK200") && oku(d, "tanimlar.abg").contains("PIST;1;DOLU;TK200"));

        calistir(d, "1\n3\ntk100\n3\n0\n");
        kontrol("IPTAL: kuyruktan cikar", !oku(d, "kuyruk.abg").contains("TK100") && oku(d, "kuyruk.abg").contains("TK200"));
        kontrol("IPTAL: durum dosyada", oku(d, "ucuslar.abg").contains("TK100;TC-JRO;Turk Hava Yollari;IST - Istanbul;ESB - Ankara;10.12.2030;09:00;10:00;IPTAL"));

        calistir(d, "1\n2\ntk200\n0\n");
        kontrol("SIL: ucus dosyadan gider", !oku(d, "ucuslar.abg").contains("TK200"));
        kontrol("SIL: kuyruktan cikar", !oku(d, "kuyruk.abg").contains("TK200"));
        kontrol("SIL: dolu pist bosalir", oku(d, "tanimlar.abg").contains("PIST;1;MUSAIT;YOK"));
        temizle(d);
    }

    // (f) stdin.encoding ile eski kod sayfasi girdisi UTF-8 dosyaya dogru yazilir
    static void kodlamaTesti() throws Exception {
        Path d = hazirla();
        Charset ibm857 = Charset.forName("IBM857");
        String girdi = "3\n1\nTK100\n12345678901\nÇağrı Öztürk\nBL-2001\n4D\n0\n";
        calistir(d, girdi.getBytes(ibm857), "-Dstdin.encoding=IBM857");
        kontrol("IBM857 girdi UTF-8 dosyada dogru ad", oku(d, "yolcular.abg").contains(";Çağrı Öztürk;"));

        Path d2 = hazirla();
        calistir(d2, girdi.getBytes(StandardCharsets.UTF_8), "-Dstdin.encoding=UTF-8");
        kontrol("UTF-8 girdi UTF-8 dosyada dogru ad", oku(d2, "yolcular.abg").contains(";Çağrı Öztürk;"));

        Path d3 = hazirla();
        Sonuc gecersiz = calistir(d3, "0\n".getBytes(StandardCharsets.UTF_8), "-Dstdin.encoding=YOKBOYLEBIRKODLAMA");
        kontrol("gecersiz kodlama adinda cokmez", gecersiz.cikis() == 0 && !gecersiz.cikti().contains("Exception"));
        temizle(d);
        temizle(d2);
        temizle(d3);
    }

    // (g) kuyruk calistirmalar arasinda kalicidir
    static void kaliciKuyrukTesti() throws Exception {
        Path d = hazirla();
        calistir(d, "2\n3\n1\nTK100\n2\n0\n");
        Sonuc ikinci = calistir(d, "2\n3\n4\n0\n0\n");
        kontrol("ikinci calistirmada kuyruk listede", ikinci.cikti().contains("TK100") && ikinci.cikti().contains("INIS"));
        Sonuc peek = calistir(d, "2\n3\n3\n0\n0\n");
        kontrol("ikinci calistirmada peek TK100", peek.cikti().contains("Siradaki ilk ucus: TK100"));

        // ucus ucuslar.abg'den elle silinirse kuyruktan da duser
        yaz(d, "ucuslar.abg", UCUSLAR.replace("TK100", "TK101"));
        calistir(d, "0\n");
        kontrol("ucusu olmayan kuyruk kaydi acilista temizlenir", !oku(d, "kuyruk.abg").contains("TK100"));
        temizle(d);
    }

    // UTF-8 olmayan tek bayt (0xFF) dosyayi "okunamadi" yapar
    static byte[] bozukBaytlar(String once) {
        byte[] bas = once.getBytes(StandardCharsets.UTF_8);
        byte[] bayt = Arrays.copyOf(bas, bas.length + 3);
        bayt[bas.length] = (byte) 0xFF;
        bayt[bas.length + 1] = (byte) 0xFE;
        bayt[bas.length + 2] = '\n';
        return bayt;
    }

    static boolean baytlarAyni(Path dizin, String ad, byte[] beklenen) throws IOException {
        return Arrays.equals(Files.readAllBytes(dizin.resolve(ad)), beklenen);
    }

    // Y1: tanimlar/kuyruk/yolcular.abg okunamazsa acilista UYARI gelir ve dosya baytlari degismez
    static void okunamayanDosyaUyarisiTesti() throws Exception {
        Path d = hazirla();
        byte[] tanim = bozukBaytlar(TANIMLAR);
        Files.write(d.resolve("tanimlar.abg"), tanim);
        Sonuc t = calistir(d, "2\n4\n0\n0\n");
        kontrol("okunamayan tanimlar: UYARI + dosya adi", t.cikti().contains("UYARI: tanimlar.abg okunamadi"));
        kontrol("okunamayan tanimlar: dosya baytlari degismedi", baytlarAyni(d, "tanimlar.abg", tanim));

        Path k = hazirla();
        byte[] kuyruk = bozukBaytlar("TK100;KALKIS\n");
        Files.write(k.resolve("kuyruk.abg"), kuyruk);
        Sonuc ks = calistir(k, "2\n3\n1\nTK200\n1\n0\n0\n");
        kontrol("okunamayan kuyruk: UYARI + dosya adi", ks.cikti().contains("UYARI: kuyruk.abg okunamadi"));
        kontrol("okunamayan kuyruk: dosya baytlari degismedi", baytlarAyni(k, "kuyruk.abg", kuyruk));

        Path y = hazirla();
        byte[] yolcu = bozukBaytlar("12345678901;Eski Yolcu;BL-0001;1A;TK100\n");
        Files.write(y.resolve("yolcular.abg"), yolcu);
        Sonuc ys = calistir(y, "3\n1\nTK100\n10000000002\nAli Veli\nBL-1001\n2B\n0\n");
        kontrol("okunamayan yolcular: UYARI + dosya adi", ys.cikti().contains("UYARI: yolcular.abg okunamadi"));
        kontrol("okunamayan yolcular: kayit hatasi gorunur", ys.cikti().contains(EklemeSonucu.KAYIT_HATASI.getMesaj())
                && !ys.cikti().contains(EklemeSonucu.BASARILI.getMesaj()));
        kontrol("okunamayan yolcular: dosya baytlari degismedi", baytlarAyni(y, "yolcular.abg", yolcu));

        Path b = hazirla();
        byte[] bozukYolcu = "bu satir bozuk\n".getBytes(StandardCharsets.UTF_8);
        Files.write(b.resolve("yolcular.abg"), bozukYolcu);
        Sonuc bs = calistir(b, "0\n");
        kontrol("bozuk yolcu satiri: sayi + korunuyor uyarisi",
                bs.cikti().contains("UYARI: 1 yolcu satiri yuklenemedi, silinmedi, dosyada korunuyor."));
        kontrol("bozuk yolcu satiri: dosya baytlari degismedi", baytlarAyni(b, "yolcular.abg", bozukYolcu));
        temizle(d);
        temizle(k);
        temizle(y);
        temizle(b);
    }

    // zaten pistteki ucak kuyruga eklenemez; siradakine izin verilemezse neden dogru soylenir
    static void pisttekiUcakTesti() throws Exception {
        Path d = hazirla();
        calistir(d, "2\n2\n1\n2\nTK100\n0\n");
        kontrol("hazirlik: Pist-1 dolu TK100", oku(d, "tanimlar.abg").contains("PIST;1;DOLU;TK100"));
        Sonuc ekle = calistir(d, "2\n3\n1\nTK100\n1\n0\n");
        kontrol("pistteki ucak kuyruga eklenmez: neden soylenir", ekle.cikti().contains("TK100 zaten Pist-1 uzerinde")
                && !ekle.cikti().contains("kuyruga eklendi"));
        kontrol("pistteki ucak kuyruk dosyasina yazilmaz", !oku(d, "kuyruk.abg").contains("TK100"));

        Sonuc ikinciPist = calistir(d, "2\n2\n2\n2\ntk100\n0\n");
        kontrol("ayni ucak ikinci piste yazilmaz: neden soylenir", ikinciPist.cikti().contains("TK100 zaten Pist-1 uzerinde")
                && !ikinciPist.cikti().contains("Pist durumu guncellendi"));
        kontrol("ayni ucak ikinci piste yazilmadi", oku(d, "tanimlar.abg").contains("PIST;2;MUSAIT;YOK"));

        // kuyruk basindaki ucak zaten pistte: neden soylenir, ucak kuyruktan cikarilmaz
        Path z = hazirla();
        yaz(z, "tanimlar.abg", TANIMLAR.replace("PIST;1;MUSAIT;YOK", "PIST;1;DOLU;TK100"));
        yaz(z, "kuyruk.abg", "TK100;KALKIS\nTK200;INIS\n");
        Sonuc bastaki = calistir(z, "2\n6\n0\n0\n");
        kontrol("2->6 bastaki ucak pistte: nedeni soyler", bastaki.cikti().contains("Izin verilemedi")
                && bastaki.cikti().contains("TK100 zaten Pist-1 uzerinde") && !bastaki.cikti().contains("ucusuna Pist"));
        kontrol("2->6 bastaki ucak pistte: kuyruk degismez", oku(z, "kuyruk.abg").startsWith("TK100;KALKIS"));

        // tum pistler dolu: "musait pist yok"
        Path m = hazirla();
        yaz(m, "tanimlar.abg", TANIMLAR.replace("PIST;1;MUSAIT;YOK", "PIST;1;DOLU;TK200")
                .replace("PIST;2;MUSAIT;YOK", "PIST;2;DOLU;PC300"));
        yaz(m, "kuyruk.abg", "TK100;KALKIS\n");
        Sonuc doluPist = calistir(m, "2\n6\n0\n0\n");
        kontrol("2->6 musait pist yok: nedeni soyler", doluPist.cikti().contains("Izin verilemedi")
                && doluPist.cikti().contains("musait pist yok") && !doluPist.cikti().contains("kuyruk bos"));
        kontrol("2->6 musait pist yok: kuyruk degismez", oku(m, "kuyruk.abg").contains("TK100;KALKIS"));

        // bos kuyruk
        Path bos = hazirla();
        Sonuc bosKuyruk = calistir(bos, "2\n6\n0\n0\n");
        kontrol("2->6 bos kuyruk: nedeni soyler", bosKuyruk.cikti().contains("Izin verilemedi")
                && bosKuyruk.cikti().contains("kuyruk bos") && !bosKuyruk.cikti().contains("musait pist yok"));
        temizle(d);
        temizle(z);
        temizle(m);
        temizle(bos);
    }

    // ORTA 10: IPTAL ucus elle piste yazilamaz
    static void iptalUcusPisteTesti() throws Exception {
        Path d = hazirla();
        Sonuc s = calistir(d, "2\n2\n1\n2\nPC300\n0\n");
        kontrol("IPTAL ucus piste yazilamaz: neden soylenir", s.cikti().contains("Iptal edilmis ucus piste yazilamaz")
                && !s.cikti().contains("Pist durumu guncellendi"));
        kontrol("IPTAL ucus piste yazilmadi", !oku(d, "tanimlar.abg").contains("PC300")
                && oku(d, "tanimlar.abg").contains("PIST;1;MUSAIT;YOK"));
        temizle(d);
    }

    public static void main(String[] args) throws Exception {
        girdiBitisiTesti();
        acilisTesti();
        yolcuMesajTesti();
        ucusEklemeTesti();
        kuyrukVePistTesti();
        yokKoduTesti();
        silmeIptalTesti();
        kodlamaTesti();
        kaliciKuyrukTesti();
        okunamayanDosyaUyarisiTesti();
        pisttekiUcakTesti();
        iptalUcusPisteTesti();

        System.out.println("Toplam: " + toplam + ", gecen: " + gecen + ", kalan: " + hataSayisi);
        if (hataSayisi > 0) {
            System.exit(1);
        }
    }
}
