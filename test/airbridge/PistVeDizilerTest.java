package airbridge;

import airbridge.datastructures.PistKuyrugu;
import airbridge.datastructures.PistVeDiziler;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

// Pist islemlerini elle kontrol eden basit test (kutuphane kullanmadan)
// Calistirma: javac -d out -sourcepath src test/airbridge/PistVeDizilerTest.java && java -cp out airbridge.PistVeDizilerTest
public class PistVeDizilerTest {
    static int toplam = 0;
    static int gecen = 0;
    static int hataSayisi = 0;

    static void kontrol(String ad, boolean sonuc) {
        System.out.println((sonuc ? "GECTI  " : "KALDI  ") + ad);
        toplam++;
        if (sonuc) {
            gecen++;
        } else {
            hataSayisi++;
        }
    }

    static String oku(Path dosya) throws java.io.IOException {
        return Files.readString(dosya, StandardCharsets.UTF_8);
    }

    static void yaz(Path dosya, String icerik) throws java.io.IOException {
        Files.write(dosya, icerik.getBytes(StandardCharsets.UTF_8));
    }

    static void klasoruSil(Path klasor) throws java.io.IOException {
        try (var akis = Files.list(klasor)) {
            for (Path p : akis.toList()) {
                Files.delete(p);
            }
        }
        Files.delete(klasor);
    }

    public static void main(String[] args) throws java.io.IOException {
        PistVeDiziler kule = new PistVeDiziler(2);

        kontrol("ilk bos pist 1 numarali olmali", kule.bosPistBul() == 1);

        kontrol("ucus ilk bos piste atanmali", kule.ucusaPistAta("TK2026") == 1);
        kontrol("atanan pist artik bos sayilmamali", kule.bosPistBul() == 2);

        kontrol("ikinci ucus 2. piste atanmali", kule.ucusaPistAta("PC100") == 2);
        kontrol("pist kalmayinca -1 donmeli", kule.ucusaPistAta("XQ300") == -1);

        kontrol("dolu pist musait yapilabilmeli", kule.pistDurumuDegistir(1, true, "YOK"));
        kontrol("bosalan pist tekrar bulunmali", kule.bosPistBul() == 1);

        kontrol("bakima alinan pist atanmamali", kule.pistiBakimaAl(1) && kule.bosPistBul() == -1);
        kontrol("bakimdaki pist dolu yapilamamali", !kule.pistDurumuDegistir(1, false, "TK1"));
        kontrol("olmayan pist icin false donmeli", !kule.pistDurumuDegistir(9, true, "YOK"));

        // dinamik pist ekleme / silme
        PistVeDiziler yeniKule = new PistVeDiziler(1);
        int eklenen = yeniKule.pistEkle();
        kontrol("pistEkle yeni numara vermeli", eklenen == 2 && yeniKule.pistSayisi() == 2);
        yeniKule.ucusaPistAta("TK1");
        kontrol("dolu pist silinememeli", !yeniKule.pistSil(1));
        kontrol("musait pist silinebilmeli", yeniKule.pistSil(2) && yeniKule.pistSayisi() == 1);
        kontrol("olmayan pist silinememeli", !yeniKule.pistSil(2));
        kontrol("silinen numara tekrar verilmemeli", yeniKule.pistEkle() == 3);
        kontrol("musaitPistSayisi dogru olmali", yeniKule.musaitPistSayisi() == 1);
        kontrol("pistGetir siradaki pisti vermeli, sinir disinda null donmeli",
                yeniKule.pistGetir(0).pistNo == 1 && yeniKule.pistGetir(0).aktifUcusKodu.equals("TK1")
                && yeniKule.pistGetir(5) == null);

        PistVeDiziler buyuk = new PistVeDiziler(0);
        for (int i = 0; i < 20; i++) {
            buyuk.pistEkle();
        }
        boolean hepsiVar = buyuk.pistSayisi() == 20;
        for (int no = 1; no <= 20; no++) {
            hepsiVar = hepsiVar && buyuk.pistDurumuDegistir(no, true, "YOK");
        }
        kontrol("kapasiteyi asan pistlerin hepsi bulunmali", hepsiVar && buyuk.bosPistBul() == 1);

        // havayolu ekleme
        int onceki = kule.getHavayollari().length;
        kontrol("yeni havayolu eklenmeli", kule.havayoluEkle("Corendon"));
        kontrol("tekrar eden havayolu eklenmemeli", !kule.havayoluEkle("Corendon"));
        kontrol("bos havayolu eklenmemeli", !kule.havayoluEkle("   ") && !kule.havayoluEkle(null));
        kontrol("havayolu sayisi 1 artmali", kule.getHavayollari().length == onceki + 1);
        kontrol("sehir/ucakId/saat eklenebilmeli", kule.sehirEkle("ASR - Kayseri")
                && kule.ucakIdEkle("TC-XYZ") && kule.saatEkle("03:00") && !kule.saatEkle("03:00"));

        // kuyruktaki ucaga pist verme
        PistVeDiziler kule2 = new PistVeDiziler(1);
        PistKuyrugu kuyruk = new PistKuyrugu();
        kontrol("bos kuyrukta -1 donmeli", kule2.siradakineIzinVer(kuyruk) == -1);
        kuyruk.sirayaEkle("TK10", "Kalkis");
        kuyruk.sirayaEkle("PC20", "Inis");
        kontrol("siradaki ucak bos pist almali", kule2.siradakineIzinVer(kuyruk) == 1
                && kuyruk.siradakiUcus().ucusKodu.equals("PC20"));
        kontrol("pist yokken -1 donmeli ve ucak kuyrukta kalmali", kule2.siradakineIzinVer(kuyruk) == -1
                && kuyruk.siradakiUcus().ucusKodu.equals("PC20"));

        // dosyaya kaydetme ve dosyadan yukleme (gecici dosya ile, gercek tanimlar.abg'ye dokunmaz)
        Path klasor = Files.createTempDirectory("airbridge-test");
        String yol = klasor.resolve("tanimlar.abg").toString();

        PistVeDiziler kayitli = new PistVeDiziler(2);
        kayitli.dosyadanYukle(yol);
        kontrol("dosya yoksa olusturulmali ve pistler kalmali",
                new java.io.File(yol).exists() && kayitli.pistSayisi() == 2);
        kontrol("dosya yokken listeler bos baslamali", kayitli.getHavayollari().length == 0);

        kayitli.havayoluEkle("Corendon");
        kayitli.sehirEkle("TZX - Trabzon");
        kayitli.pistEkle();
        kayitli.pistiBakimaAl(1);
        kayitli.ucusaPistAta("TK77");
        kontrol("; iceren deger eklenmemeli", !kayitli.havayoluEkle("Bozuk;Deger"));

        PistVeDiziler yeniden = new PistVeDiziler(0);
        yeniden.dosyadanYukle(yol);
        kontrol("eklenen havayolu ve sehir dosyadan geri gelmeli",
                yeniden.getHavayollari().length == 1 && yeniden.getHavayollari()[0].equals("Corendon")
                && yeniden.getSehirler().length == 1 && yeniden.getSehirler()[0].equals("TZX - Trabzon"));
        kontrol("pist sayisi ve durumlari dosyadan geri gelmeli",
                yeniden.pistSayisi() == 3 && yeniden.bosPistBul() == 3 && yeniden.musaitPistSayisi() == 1);
        kontrol("yeni pist numarasi kaldigi yerden devam etmeli", yeniden.pistEkle() == 4);

        DosyaYoneticisi.dosyayiYenidenYaz(yol,
                "HAVAYOLU;AJet\nSACMA SATIR\nPIST;x;MUSAIT;YOK\nPIST;7;UCUYOR;YOK\nPIST;3;DOLU;TK9\n");
        PistVeDiziler bozuk = new PistVeDiziler(2);
        bozuk.dosyadanYukle(yol);
        kontrol("bozuk satirlar atlanmali, saglam olanlar okunmali",
                bozuk.getHavayollari().length == 1 && bozuk.pistSayisi() == 1
                && bozuk.bosPistBul() == -1 && bozuk.pistEkle() == 8);

        // silinen ucusun pistte kalmamasi
        PistVeDiziler silmeKulesi = new PistVeDiziler(2);
        silmeKulesi.ucusaPistAta("TK50");
        silmeKulesi.ucusaPistAta("TK51");
        kontrol("ucusun pisti bosaltilmali", silmeKulesi.ucusPistiniBosalt("TK50") && silmeKulesi.bosPistBul() == 1);
        kontrol("pistte olmayan ucus icin false donmeli", !silmeKulesi.ucusPistiniBosalt("TK50")
                && !silmeKulesi.ucusPistiniBosalt("YOK99") && silmeKulesi.musaitPistSayisi() == 1);
        kontrol("diger pist dolu kalmali", silmeKulesi.pistGetir(1).aktifUcusKodu.equals("TK51"));

        // ayni pist numarasi dosyada iki kez yazilmissa ilki gecerli olmali
        DosyaYoneticisi.dosyayiYenidenYaz(yol, "PIST;1;MUSAIT;YOK\nPIST;1;DOLU;TK9\nPIST;2;MUSAIT;YOK\n");
        PistVeDiziler tekrarli = new PistVeDiziler(0);
        tekrarli.dosyadanYukle(yol);
        kontrol("tekrar eden pist numarasi atlanmali",
                tekrarli.pistSayisi() == 2 && tekrarli.musaitPistSayisi() == 2);

        kontrol("; iceren ucus kodu pist yazimi icin reddedilmeli",
                !tekrarli.pistDurumuDegistir(1, false, "TK;1") && tekrarli.musaitPistSayisi() == 2);
        yaz(Path.of(yol), "PIST;1;DOLU;TK;1\nPIST;2;MUSAIT;YOK\n");
        PistVeDiziler noktali = new PistVeDiziler(0);
        noktali.dosyadanYukle(yol);
        kontrol("elle yazilmis ; iceren ucus kodu TK;1 olarak okunmali",
                noktali.pistGetir(0).aktifUcusKodu.equals("TK;1"));

        noktali.pistDurumuDegistir(1, true, "YOK");
        noktali.pistSil(1);
        noktali.pistSil(2);
        PistVeDiziler pistsiz = new PistVeDiziler(4);
        pistsiz.dosyadanYukle(yol);
        kontrol("tum pistler silindiyse yeniden acilista geri gelmemeli", pistsiz.pistSayisi() == 0);
        kontrol("pistsiz kulede yeni pist 1 numarayi almali", pistsiz.pistEkle() == 1);

        // okunamayan (UTF-8 olmayan) dosya sonraki degisiklikte ezilmemeli
        byte[] bozukBaytlar = {'S', 'E', 'H', 'I', 'R', ';', (byte) 0xDD, '\n'};
        java.nio.file.Files.write(java.nio.file.Path.of(yol), bozukBaytlar);
        PistVeDiziler okunamayan = new PistVeDiziler(2);
        okunamayan.dosyadanYukle(yol);
        okunamayan.pistEkle();
        kontrol("okunamayan dosyanin uzerine yazilmamali",
                java.nio.file.Files.size(java.nio.file.Path.of(yol)) == bozukBaytlar.length);

        // Y1: okunamayan dosya arayuze bildirilmeli, mesaj dosya adini soylemeli
        String hata = okunamayan.dosyaHatasi();
        kontrol("okunamayan dosyada dosyaHatasi dolu ve dosya adini soyluyor",
                hata != null && hata.contains("tanimlar.abg"));
        kontrol("okunabilen dosyada ve dosyasiz kulede dosyaHatasi null",
                kayitli.dosyaHatasi() == null && new PistVeDiziler(2).dosyaHatasi() == null);
        yaz(Path.of(yol), "SEHIR;IST\n");
        okunamayan.dosyadanYukle(yol);
        kontrol("dosya duzeltilip yeniden yuklenince dosyaHatasi null", okunamayan.dosyaHatasi() == null);

        klasoruSil(klasor);

        bozukSatirTesti();
        pistDurumuKurallariTesti();
        atamaTesti();
        ayniUcusTekPistTesti();

        System.out.println("\nToplam: " + toplam + ", gecen: " + gecen + ", kalan: " + hataSayisi);
        if (hataSayisi > 0) {
            System.exit(1);
        }
    }

    // islenemeyen satirlar silinmemeli, kayitta birebir geri yazilmali
    static void bozukSatirTesti() throws java.io.IOException {
        Path klasor = Files.createTempDirectory("airbridge-test");
        try {
            Path dosya = klasor.resolve("tanimlar.abg");
            String bozukIcerik = "PIST;1;MUSAIT;YOK\nPIST;2;musait;YOK\nPIST;x;MUSAIT;YOK\n"
                    + "PIST;7;UCUYOR;YOK\nSACMA SATIR\n";
            yaz(dosya, bozukIcerik);
            PistVeDiziler kule = new PistVeDiziler(0);
            kule.dosyadanYukle(dosya.toString());
            kontrol("kucuk harfli durum kurtarilmali, bozuk pistler yuklenmemeli",
                    kule.pistSayisi() == 2 && kule.musaitPistSayisi() == 2);
            kontrol("uc bozuk satir sayilmali", kule.bozukSatirSayisi() == 3);
            kontrol("yuklemek dosyayi degistirmemeli", oku(dosya).equals(bozukIcerik));
            kontrol("okunabilen bozuk numara (7) yeniden verilmemeli", kule.pistEkle() == 8);
            kontrol("uc bozuk satir dosyada birebir kalmali, gecerli satirlar basta olmali", oku(dosya).equals(
                    "PIST;1;MUSAIT;YOK\nPIST;2;MUSAIT;YOK\nPIST;8;MUSAIT;YOK\n"
                    + "PIST;x;MUSAIT;YOK\nPIST;7;UCUYOR;YOK\nSACMA SATIR\n"));
            PistVeDiziler ikinci = new PistVeDiziler(0);
            ikinci.dosyadanYukle(dosya.toString());
            kontrol("tekrar yuklemede bozuk satir sayisi ve pistler ayni kalmali",
                    ikinci.bozukSatirSayisi() == 3 && ikinci.pistSayisi() == 3);

            // tanim ve tekrar eden pist satirlari
            yaz(dosya, "HAVAYOLU;\nHAVAYOLU;A\nHAVAYOLU;A\n\nSEHIR;X\nUCAK;Y\nPIST;1;MUSAIT;YOK\nPIST;1;DOLU;TK9\n");
            PistVeDiziler tanimli = new PistVeDiziler(0);
            tanimli.dosyadanYukle(dosya.toString());
            kontrol("bos/tekrar tanim ve bos satir atilmali, bilinmeyen tur ve tekrar pist korunmali",
                    tanimli.getHavayollari().length == 1 && tanimli.getSehirler().length == 1
                    && tanimli.bozukSatirSayisi() == 2 && tanimli.pistSayisi() == 1);
            tanimli.sehirEkle("Y");
            kontrol("kayitta atilanlar gitmeli, korunanlar kalmali", oku(dosya).equals(
                    "HAVAYOLU;A\nSEHIR;X\nSEHIR;Y\nPIST;1;MUSAIT;YOK\nUCAK;Y\nPIST;1;DOLU;TK9\n"));

            // BOM'lu dosya
            yaz(dosya, "\uFEFFHAVAYOLU;THY\nPIST;1;MUSAIT;YOK\n");
            PistVeDiziler bomlu = new PistVeDiziler(0);
            bomlu.dosyadanYukle(dosya.toString());
            kontrol("BOM'lu dosyada ilk satir okunmali", bomlu.getHavayollari().length == 1
                    && bomlu.getHavayollari()[0].equals("THY") && bomlu.bozukSatirSayisi() == 0);
            bomlu.saatEkle("10:00");
            kontrol("kayitta BOM yazilmamali", oku(dosya).startsWith("HAVAYOLU;THY\n"));

            kontrol("dosyasiz kulede bozuk satir 0 olmali", new PistVeDiziler(2).bozukSatirSayisi() == 0);
        } finally {
            klasoruSil(klasor);
        }
    }

    // pist yazim kurallari: gecersiz kod, dolu pist, hicbir red dosyayi degistirmemeli
    static void pistDurumuKurallariTesti() throws java.io.IOException {
        Path klasor = Files.createTempDirectory("airbridge-test");
        try {
            Path dosya = klasor.resolve("tanimlar.abg");
            PistVeDiziler kule = new PistVeDiziler(2);
            kule.dosyadanYukle(dosya.toString());
            String baslangic = oku(dosya);

            kontrol("null kod reddedilmeli", !kule.pistDurumuDegistir(1, false, null));
            kontrol("bos kod reddedilmeli", !kule.pistDurumuDegistir(1, false, "")
                    && !kule.pistDurumuDegistir(1, false, "   "));
            kontrol("YOK kodu harf farksiz reddedilmeli", !kule.pistDurumuDegistir(1, false, "YOK")
                    && !kule.pistDurumuDegistir(1, false, "yok") && !kule.pistDurumuDegistir(1, false, " Yok "));
            kontrol("; ve satir sonu iceren kod reddedilmeli", !kule.pistDurumuDegistir(1, false, "TK;1")
                    && !kule.pistDurumuDegistir(1, false, "TK\n1") && !kule.pistDurumuDegistir(1, false, "TK\r1"));
            kontrol("reddedilen yazimlar dosyayi degistirmemeli ve DOLU yazmamali",
                    oku(dosya).equals(baslangic) && !oku(dosya).contains("PIST;1;DOLU;")
                    && kule.musaitPistSayisi() == 2);

            kontrol("gecerli kod pisti doldurmali", kule.pistDurumuDegistir(1, false, " TK1 ")
                    && kule.pistGetir(0).aktifUcusKodu.equals("TK1") && oku(dosya).contains("PIST;1;DOLU;TK1\n"));
            String doluHal = oku(dosya);
            kontrol("dolu piste ikinci ucus yazilamamali, eski kod durmali",
                    !kule.pistDurumuDegistir(1, false, "TK2") && kule.pistGetir(0).aktifUcusKodu.equals("TK1")
                    && oku(dosya).equals(doluHal));
            kontrol("dolu pist once bosaltilinca yeni ucus alabilmeli", kule.pistDurumuDegistir(1, true, "YOK")
                    && kule.pistDurumuDegistir(1, false, "TK2") && kule.pistGetir(0).aktifUcusKodu.equals("TK2"));
            kule.pistiBakimaAl(2);
            String bakimHal = oku(dosya);
            kontrol("bakimdaki pist dolu yapilamamali ve dosya degismemeli",
                    !kule.pistDurumuDegistir(2, false, "TK3") && oku(dosya).equals(bakimHal));
        } finally {
            klasoruSil(klasor);
        }
    }

    // Y3: ayni ucus iki piste yazilamaz; silinen ucusun dolu kalan butun pistleri bosalir
    static void ayniUcusTekPistTesti() throws java.io.IOException {
        Path klasor = Files.createTempDirectory("airbridge-test");
        try {
            Path dosya = klasor.resolve("tanimlar.abg");
            // eski surumde ayni ucus iki piste yazilmis olabilir
            yaz(dosya, "PIST;1;DOLU;TK3\nPIST;2;DOLU;TK3\nPIST;3;DOLU;TK4\nPIST;4;MUSAIT;YOK\n");
            PistVeDiziler kule = new PistVeDiziler(0);
            kule.dosyadanYukle(dosya.toString());
            String once = oku(dosya);

            kontrol("pistteki ucus baska piste elle yazilamamali",
                    !kule.pistDurumuDegistir(4, false, "TK3") && !kule.pistDurumuDegistir(4, false, " TK4 ")
                    && kule.musaitPistSayisi() == 1 && oku(dosya).equals(once));
            kontrol("pistteki ucusa ikinci pist atanamamali",
                    kule.ucusaPistAta("TK4") == -1 && kule.musaitPistSayisi() == 1);
            kontrol("ucusunPistNo ilk dolu pisti vermeli, yoksa -1",
                    kule.ucusunPistNo("TK3") == 1 && kule.ucusunPistNo("TK4") == 3 && kule.ucusunPistNo("TK9") == -1
                    && kule.ucusunPistNo(null) == -1);

            kontrol("silinen ucusun butun pistleri bosalmali", kule.ucusPistiniBosalt("TK3")
                    && kule.musaitPistSayisi() == 3 && kule.pistGetir(2).aktifUcusKodu.equals("TK4"));
            kontrol("dosyada silinen ucus kalmamali, digeri durmali",
                    !oku(dosya).contains("TK3") && oku(dosya).contains("PIST;3;DOLU;TK4\n"));
            kontrol("bosalan ucus yeniden yalniz bir piste yazilabilmeli",
                    kule.pistDurumuDegistir(4, false, "TK3") && !kule.pistDurumuDegistir(1, false, "TK3")
                    && kule.ucusunPistNo("TK3") == 4);
        } finally {
            klasoruSil(klasor);
        }
    }

    // ucusaPistAta ve siradakineIzinVer basarisiz atamada ucagi kaybetmemeli
    static void atamaTesti() {
        PistVeDiziler kule = new PistVeDiziler(1);
        kontrol("ucusaPistAta bos kodda -1 donmeli", kule.ucusaPistAta("") == -1 && kule.ucusaPistAta(null) == -1
                && kule.ucusaPistAta("TK;1") == -1 && kule.ucusaPistAta("yok") == -1);
        kontrol("basarisiz atama pisti doldurmamali", kule.musaitPistSayisi() == 1 && kule.bosPistBul() == 1);

        kontrol("null kuyrukta -1 donmeli", kule.siradakineIzinVer(null) == -1);

        // pist yokken ucak kuyruktan cikmamali
        PistVeDiziler pistsiz = new PistVeDiziler(0);
        PistKuyrugu kuyruk = new PistKuyrugu();
        kuyruk.sirayaEkle("TK1", "KALKIS");
        kontrol("pist yokken ucak kaybolmamali", pistsiz.siradakineIzinVer(kuyruk) == -1
                && kuyruk.ucakSayisi() == 1 && kuyruk.siradakiUcus().ucusKodu.equals("TK1"));

        // "YOK" kodlu ucak kuyruga hic girmez, boylece pist atamasi sirasinda takilip kalamaz
        PistKuyrugu kotu = new PistKuyrugu();
        kontrol("YOK kodlu ucak kuyruga girmemeli, izin verilememeli", !kotu.sirayaEkle("YOK", "INIS")
                && kule.siradakineIzinVer(kotu) == -1 && kotu.bosMu() && kule.musaitPistSayisi() == 1);

        kontrol("atama basariliysa ucak kuyruktan cikmali", kule.siradakineIzinVer(kuyruk) == 1
                && kuyruk.bosMu() && kule.pistGetir(0).aktifUcusKodu.equals("TK1"));
    }
}
