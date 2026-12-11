package airbridge;

import airbridge.datastructures.UcusBagliListe;
import airbridge.model.FlightStatus;
import airbridge.model.UcusNode;
import airbridge.model.YolcuNode;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

// Ucus bagli listesini ve ucuslar.abg / yolcular.abg kaliciligini elle kontrol eden test (kutuphane yok).
// Gercek dosyalara dokunmaz: iki dosya yolu da gecici bir dizine cevrilir, sonda dizin silinir.
public class UcusTest {
    static int toplam = 0;
    static int gecen = 0;

    static Path dizin;
    static Path ucusYolu;
    static Path yolcuYolu;

    static void kontrol(String ad, boolean sonuc) {
        toplam++;
        if (sonuc) {
            gecen++;
        }
        System.out.println((sonuc ? "GECTI  " : "KALDI  ") + ad);
    }

    // Ornek ucus satiri, yalniz kod ve durum degisir
    static String satir(String kod, String durum) {
        return kod + ";U1;THY;IST - Istanbul;ESB - Ankara;08.12.2026;10:00;11:00;" + durum;
    }

    static String yolcuSatiri(String tc, String koltuk, String ucusKodu) {
        return tc + ";Ad Soyad;BLT-" + tc + ";" + koltuk + ";" + ucusKodu;
    }

    static void yaz(Path yol, String icerik) throws IOException {
        Files.writeString(yol, icerik, StandardCharsets.UTF_8);
    }

    static String oku(Path yol) throws IOException {
        return Files.readString(yol, StandardCharsets.UTF_8);
    }

    // Dosyada bu satir birebir (tam satir olarak) var mi
    static boolean satirVar(Path yol, String aranan) throws IOException {
        for (String s : oku(yol).split("\n")) {
            if (s.equals(aranan)) {
                return true;
            }
        }
        return false;
    }

    static int satirSayisi(Path yol) throws IOException {
        int sayi = 0;
        for (String s : oku(yol).split("\n")) {
            if (!s.isBlank()) {
                sayi++;
            }
        }
        return sayi;
    }

    static int ucusSayisi(UcusBagliListe liste) {
        int sayi = 0;
        for (UcusNode u = liste.getHead(); u != null; u = u.next) {
            sayi++;
        }
        return sayi;
    }

    static boolean tmpYok() throws IOException {
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(dizin)) {
            for (Path p : ds) {
                if (p.getFileName().toString().endsWith(".tmp")) {
                    return false;
                }
            }
        }
        return true;
    }

    static UcusBagliListe yukle() {
        UcusBagliListe liste = new UcusBagliListe();
        liste.dosyadanUcuslariYukle();
        return liste;
    }

    static void temizle() throws IOException {
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(dizin)) {
            for (Path p : ds) {
                Files.delete(p);
            }
        }
    }

    public static void main(String[] args) throws IOException {
        dizin = Files.createTempDirectory("airbridge-test");
        ucusYolu = dizin.resolve("ucuslar.abg");
        yolcuYolu = dizin.resolve("yolcular.abg");
        DosyaYoneticisi.ucusDosyasiniDegistir(ucusYolu);
        DosyaYoneticisi.yolcuDosyasiniDegistir(yolcuYolu);
        try {
            v1BozukSatirlar();
            tekrarEdenKod();
            bomVeCrlf();
            dosyaYok();
            utf8Degil();
            satirSonuOlmayanDosya();
            v2YetimYolcu();
            v3Erteleme();
            v4Dogrulama();
            ucusSilYolculariSiler();
            k2BozukSatirKoduEklenemez();
            bosAlanliBozukSatirEklemeyiBozmaz();
            y1YolcuDosyasiOkunamaz();
            orta3CakisanYolcuSatirlari();
            orta2SilmeYazilamazsaGeriAlinir();
            orta4TurkceYereldeRotaAramasi();
        } finally {
            temizle();
            Files.delete(dizin);
        }

        int kalan = toplam - gecen;
        System.out.println("Toplam: " + toplam + ", gecen: " + gecen + ", kalan: " + kalan);
        if (kalan > 0) {
            System.exit(1);
        }
    }

    static void v1BozukSatirlar() throws IOException {
        temizle();
        String a3 = "A3;U1;THY;IST - Istanbul;ESB - Ankara;08.12.2026;10:00;11:00";
        String a4 = satir("A4", "ZAMANINDA") + ";FAZLA";
        yaz(ucusYolu, satir("A1", "ZAMANINDA") + "\n" + satir("A2", "zamaninda") + "\n"
                + a3 + "\n" + a4 + "\n" + satir("A5", "HAVADA") + "\n");

        UcusBagliListe liste = yukle();
        kontrol("V1: A1, A2, A5 yuklendi", liste.ucusBul("A1") != null && liste.ucusBul("A2") != null
                && liste.ucusBul("A5") != null && ucusSayisi(liste) == 3);
        kontrol("V1: kucuk harf durum kurtarildi", liste.ucusBul("A2").durum == FlightStatus.ZAMANINDA);
        kontrol("V1: A3 ve A4 yuklenmedi", liste.ucusBul("A3") == null && liste.ucusBul("A4") == null);
        kontrol("V1: bozukSatirSayisi 2", liste.bozukSatirSayisi() == 2);
        kontrol("V1: dosyaHatasi null", liste.dosyaHatasi() == null);

        kontrol("V1: durumGuncelle basarili", liste.durumGuncelle("A1", FlightStatus.HAVADA));
        kontrol("V1: A3 satiri birebir duruyor", satirVar(ucusYolu, a3));
        kontrol("V1: A4 satiri birebir duruyor", satirVar(ucusYolu, a4));
        kontrol("V1: A1 yeni durumla yazildi", satirVar(ucusYolu, satir("A1", "HAVADA")));
        kontrol("V1: A2 buyuk harfle yazildi", satirVar(ucusYolu, satir("A2", "ZAMANINDA")));
        kontrol("V1: .tmp kalmadi", tmpYok());

        UcusBagliListe tekrar = yukle();
        kontrol("V1: yeniden yuklemede ayni", ucusSayisi(tekrar) == 3 && tekrar.bozukSatirSayisi() == 2
                && tekrar.ucusBul("A1").durum == FlightStatus.HAVADA);
        kontrol("V1: ikinci kayitta da bozuk satirlar duruyor",
                tekrar.durumGuncelle("A5", FlightStatus.INDI) && satirVar(ucusYolu, a3) && satirVar(ucusYolu, a4)
                && satirSayisi(ucusYolu) == 5);
    }

    static void tekrarEdenKod() throws IOException {
        temizle();
        String ikinci = "D1;U9;Pegasus;ADB - Izmir;AYT - Antalya;09.12.2026;12:00;13:00;IPTAL";
        yaz(ucusYolu, satir("D1", "ZAMANINDA") + "\n" + ikinci + "\n");

        UcusBagliListe liste = yukle();
        kontrol("tekrar: ilk D1 yuklendi", ucusSayisi(liste) == 1 && liste.ucusBul("D1").ucakId.equals("U1"));
        kontrol("tekrar: ikinci D1 bozuk sayildi", liste.bozukSatirSayisi() == 1);
        kontrol("tekrar: kayit sonrasi ikinci satir korundu",
                liste.durumGuncelle("D1", FlightStatus.HAVADA) && satirVar(ucusYolu, ikinci));
    }

    static void bomVeCrlf() throws IOException {
        temizle();
        yaz(ucusYolu, "﻿" + satir("B1", "ZAMANINDA") + "\r\n" + satir("B2", "INDI") + "\r\n");

        UcusBagliListe liste = yukle();
        kontrol("BOM: ilk satirin kodu BOM'suz", liste.ucusBul("B1") != null);
        kontrol("CRLF: durum ayristi, bozuk yok",
                liste.ucusBul("B2") != null && liste.ucusBul("B2").durum == FlightStatus.INDI
                && liste.bozukSatirSayisi() == 0);
        liste.durumGuncelle("B1", FlightStatus.HAVADA);
        String icerik = oku(ucusYolu);
        kontrol("BOM/CRLF: yazilan dosyada BOM ve \\r yok", !icerik.contains("﻿") && !icerik.contains("\r"));
    }

    static void dosyaYok() throws IOException {
        temizle();
        UcusBagliListe liste = yukle();
        kontrol("dosya yok: bos liste, hata yok", liste.getHead() == null && liste.dosyaHatasi() == null
                && liste.bozukSatirSayisi() == 0);
        kontrol("dosya yok: aciliste dosya yazilmadi", Files.notExists(ucusYolu) && Files.notExists(yolcuYolu));
        UcusNode yeni = new UcusNode("Y1", "U1", "THY", "IST", "ESB", "08.12.2026", "10:00", "11:00");
        kontrol("dosya yok: ekleme dosyayi olusturur", liste.ucusEkle(yeni) && satirSayisi(ucusYolu) == 1);
    }

    static void utf8Degil() throws IOException {
        temizle();
        byte[] baytlar = (satir("Z1", "ZAMANINDA") + "\n").getBytes(StandardCharsets.UTF_8);
        baytlar[10] = (byte) 0xFF; // gecersiz UTF-8 bayti
        Files.write(ucusYolu, baytlar);

        UcusBagliListe liste = yukle();
        kontrol("UTF-8 degil: dosyaHatasi dolu", liste.dosyaHatasi() != null);
        kontrol("UTF-8 degil: liste bos", liste.getHead() == null);
        UcusNode yeni = new UcusNode("Z2", "U1", "THY", "IST", "ESB", "08.12.2026", "10:00", "11:00");
        kontrol("UTF-8 degil: ucusEkle false", !liste.ucusEkle(yeni));
        kontrol("UTF-8 degil: ucusEkleHatasi dosya hatasini soyler",
                liste.dosyaHatasi().equals(liste.ucusEkleHatasi(yeni)));
        kontrol("UTF-8 degil: ucuslariKaydet false", !liste.ucuslariKaydet());
        kontrol("UTF-8 degil: dosya baytlari degismedi", Arrays.equals(baytlar, Files.readAllBytes(ucusYolu)));
        kontrol("UTF-8 degil: .tmp kalmadi", tmpYok());
    }

    static void satirSonuOlmayanDosya() throws IOException {
        temizle();
        yaz(ucusYolu, satir("N1", "ZAMANINDA"));
        UcusBagliListe liste = yukle();
        UcusNode yeni = new UcusNode("N2", "U1", "THY", "IST", "ESB", "08.12.2026", "10:00", "11:00");
        kontrol("satir sonu yok: ucus eklendi", liste.ucusEkle(yeni));
        kontrol("satir sonu yok: ucus satirlari yapismadi",
                satirVar(ucusYolu, satir("N1", "ZAMANINDA")) && satirSayisi(ucusYolu) == 2
                && ucusSayisi(yukle()) == 2);

        yaz(yolcuYolu, yolcuSatiri("11111111111", "1A", "N1"));
        DosyaYoneticisi.yolcuyuDosyayaEkle(new YolcuNode("22222222222", "Ad Soyad", "BLT-2", "1B", "N1"));
        kontrol("satir sonu yok: yolcu satirlari yapismadi",
                satirVar(yolcuYolu, yolcuSatiri("11111111111", "1A", "N1"))
                && satirVar(yolcuYolu, "22222222222;Ad Soyad;BLT-2;1B;N1") && satirSayisi(yolcuYolu) == 2);
        kontrol("satir sonu yok: .tmp kalmadi", tmpYok());
    }

    static void v2YetimYolcu() throws IOException {
        temizle();
        yaz(ucusYolu, satir("K1", "ZAMANINDA") + "\n");
        String k1Yolcu = yolcuSatiri("10000000001", "1A", "K1");
        String x9Yolcu1 = yolcuSatiri("10000000002", "1A", "X9");
        String x9Yolcu2 = yolcuSatiri("10000000003", "1B", "X9");
        String yolcuIcerik = k1Yolcu + "\n" + x9Yolcu1 + "\n" + x9Yolcu2 + "\n";
        yaz(yolcuYolu, yolcuIcerik);

        UcusBagliListe liste = yukle();
        kontrol("V2: K1 yolcusu baglandi", liste.ucusBul("K1").yolcular.yolcuSayisi() == 1);
        kontrol("V2: yetim X9 yolculari baglanmadi", liste.ucusBul("X9") == null);
        kontrol("V2: aciliste yolcu dosyasi degismedi", oku(yolcuYolu).equals(yolcuIcerik));

        UcusNode x9 = new UcusNode("X9", "U1", "THY", "IST", "ESB", "08.12.2026", "10:00", "11:00");
        kontrol("V2: X9 ucusu eklendi", liste.ucusEkle(x9));
        kontrol("V2: yeni X9'da yolcu yok", liste.ucusBul("X9").yolcular.yolcuSayisi() == 0);
        kontrol("V2: eski X9 yolcu satirlari silindi",
                !satirVar(yolcuYolu, x9Yolcu1) && !satirVar(yolcuYolu, x9Yolcu2));
        kontrol("V2: K1 yolcu satiri duruyor", satirVar(yolcuYolu, k1Yolcu));
        UcusBagliListe tekrar = yukle();
        kontrol("V2: yeniden yuklemede X9 bos, K1 dolu",
                tekrar.ucusBul("X9").yolcular.yolcuSayisi() == 0 && tekrar.ucusBul("K1").yolcular.yolcuSayisi() == 1);
    }

    static void v3Erteleme() throws IOException {
        temizle();
        yaz(ucusYolu, satir("I1", "IPTAL") + "\n" + satir("D2", "INDI") + "\n" + satir("G1", "ZAMANINDA") + "\n");
        UcusBagliListe liste = yukle();

        kontrol("V3: iptal ucus ertelenemez", !liste.saatErtele("I1", "12:00", "13:00")
                && liste.ucusBul("I1").durum == FlightStatus.IPTAL && liste.ucusBul("I1").kalkisSaati.equals("10:00"));
        kontrol("V3: iptal mesaji",
                "Iptal edilen ucus ertelenemez.".equals(liste.saatErteleHatasi("I1", "12:00", "13:00")));
        kontrol("V3: inmis ucus ertelenemez", !liste.saatErtele("D2", "12:00", "13:00")
                && liste.ucusBul("D2").durum == FlightStatus.INDI);
        kontrol("V3: inis mesaji",
                "Inis yapmis ucus ertelenemez.".equals(liste.saatErteleHatasi("D2", "12:00", "13:00")));
        kontrol("V3: olmayan ucus mesaji", "Ucus bulunamadi.".equals(liste.saatErteleHatasi("YOK", "12:00", "13:00")));

        String saatMesaj = "Saatler SS:DD biciminde olmali (00:00 - 23:59).";
        kontrol("V3: bos saat false", !liste.saatErtele("G1", "", "13:00"));
        kontrol("V3: null saat false", !liste.saatErtele("G1", "12:00", null));
        kontrol("V3: bozuk saat false", !liste.saatErtele("G1", "25:00", "13:00"));
        kontrol("V3: bozuk saat mesaji", saatMesaj.equals(liste.saatErteleHatasi("G1", "12:60", "13:00")));
        kontrol("V3: reddedilen ertelemede durum/saat degismedi",
                liste.ucusBul("G1").durum == FlightStatus.ZAMANINDA && liste.ucusBul("G1").kalkisSaati.equals("10:00"));
        kontrol("V3: gecerli erteleme hatasiz", liste.saatErteleHatasi("G1", "9:05", "9:50") == null);

        kontrol("V3: gecerli erteleme basarili", liste.saatErtele("G1", "9:05", "9:50"));
        UcusNode g1 = liste.ucusBul("G1");
        kontrol("V3: saatler normallesti, durum GECIKMELI", g1.kalkisSaati.equals("09:05")
                && g1.varisSaati.equals("09:50") && g1.durum == FlightStatus.GECIKMELI);
        kontrol("V3: dosyada normallesmis",
                satirVar(ucusYolu, "G1;U1;THY;IST - Istanbul;ESB - Ankara;08.12.2026;09:05;09:50;GECIKMELI"));
    }

    static void v4Dogrulama() throws IOException {
        temizle();
        yaz(ucusYolu, satir("TK1", "ZAMANINDA") + "\n");
        UcusBagliListe liste = yukle();
        byte[] once = Files.readAllBytes(ucusYolu);

        UcusNode u = new UcusNode("V1", "U1", "THY", "IST", "ESB", "31.02.2027", "10:00", "11:00");
        kontrol("V4: bozuk tarih reddedildi", !liste.ucusEkle(u) && "Tarih GG.AA.YYYY biciminde ve gercek bir gun olmali."
                .equals(liste.ucusEkleHatasi(u)));
        u = new UcusNode("V2", "U1", "THY", "IST", "ESB", "08.12.2026", "24:00", "11:00");
        kontrol("V4: bozuk saat reddedildi", !liste.ucusEkle(u));
        u = new UcusNode("V3", "U1", "THY", "IST", " ist ", "08.12.2026", "10:00", "11:00");
        kontrol("V4: ayni kalkis-varis reddedildi", !liste.ucusEkle(u)
                && "Kalkis ve varis yeri ayni olamaz.".equals(liste.ucusEkleHatasi(u)));
        u = new UcusNode("tk1", "U1", "THY", "IST", "ESB", "08.12.2026", "10:00", "11:00");
        kontrol("V4: TK1 varken tk1 reddedildi", !liste.ucusEkle(u)
                && "Bu ucus kodu zaten kayitli.".equals(liste.ucusEkleHatasi(u)));
        kontrol("V4: ucusEkle(null) false", !liste.ucusEkle(null));
        kontrol("V4: reddedilen eklemeler dosyayi degistirmedi",
                Arrays.equals(once, Files.readAllBytes(ucusYolu)) && ucusSayisi(liste) == 1);

        UcusNode yeni = new UcusNode(" pi10 ", " TC-X ", " THY ", " IST ", " ESB ", "8.1.2027", "9:05", "10:30");
        kontrol("V4: ucusEkleHatasi null ve dugumu degistirmiyor",
                liste.ucusEkleHatasi(yeni) == null && yeni.ucusKodu.equals(" pi10 ") && yeni.tarih.equals("8.1.2027"));
        kontrol("V4: gecerli ucus eklendi", liste.ucusEkle(yeni));
        kontrol("V4: dugum normallesti", yeni.ucusKodu.equals("PI10") && yeni.ucakId.equals("TC-X")
                && yeni.havayolu.equals("THY") && yeni.kalkisYeri.equals("IST") && yeni.varisYeri.equals("ESB")
                && yeni.tarih.equals("08.01.2027") && yeni.kalkisSaati.equals("09:05")
                && yeni.varisSaati.equals("10:30") && liste.ucusBul("PI10") == yeni);
        kontrol("V4: dosyada normallesmis",
                satirVar(ucusYolu, "PI10;TC-X;THY;IST;ESB;08.01.2027;09:05;10:30;ZAMANINDA"));
        kontrol("V4: durumGuncelle(kod, null) false",
                !liste.durumGuncelle("TK1", null) && liste.ucusBul("TK1").durum == FlightStatus.ZAMANINDA);
        kontrol("V4: ucusBul birebir eslesme", liste.ucusBul("pi10") == null);
    }

    static void ucusSilYolculariSiler() throws IOException {
        temizle();
        yaz(ucusYolu, satir("S1", "ZAMANINDA") + "\n" + satir("K1", "ZAMANINDA") + "\n");
        String s1a = yolcuSatiri("10000000001", "1A", "S1");
        String s1b = yolcuSatiri("10000000002", "1B", "S1");
        String k1 = yolcuSatiri("10000000003", "1A", "K1");
        yaz(yolcuYolu, s1a + "\n" + k1 + "\n" + s1b + "\n");

        UcusBagliListe liste = yukle();
        kontrol("sil: ucus silindi", liste.ucusSil("S1") && liste.ucusBul("S1") == null
                && !satirVar(ucusYolu, satir("S1", "ZAMANINDA")));
        kontrol("sil: S1 yolcu satirlari gitti, K1 duruyor",
                !satirVar(yolcuYolu, s1a) && !satirVar(yolcuYolu, s1b) && satirVar(yolcuYolu, k1));
        kontrol("sil: olmayan ucus false", !liste.ucusSil("YOK"));
        kontrol("sil: .tmp kalmadi", tmpYok());
    }

    // K2: satiri bozuk ucusun koduyla yeni ucus eklenmez; bozuk satir da yolculari da korunur
    static void k2BozukSatirKoduEklenemez() throws IOException {
        temizle();
        String bozukTk2000 = "TK2000;U1;THY;IST - Istanbul;ESB - Ankara;08.12.2026;10:00;11:00"; // son alan silinmis
        String bozukKucuk = " tk2001;U1;THY;IST - Istanbul;ESB - Ankara;08.12.2026;10:00";
        yaz(ucusYolu, bozukTk2000 + "\n" + bozukKucuk + "\n" + satir("TK2002", "ZAMANINDA") + "\n");
        StringBuilder yolcular = new StringBuilder();
        for (int i = 0; i < 40; i++) {
            String koltuk = (i / 6 + 1) + "ABCDEF".substring(i % 6, i % 6 + 1);
            yolcular.append(yolcuSatiri(String.valueOf(10000000000L + i), koltuk, "TK2000")).append("\n");
        }
        yaz(yolcuYolu, yolcular.toString());
        byte[] ucusOnce = Files.readAllBytes(ucusYolu);

        UcusBagliListe liste = yukle();
        kontrol("K2: bozuk satirlar sayildi, TK2000 listede yok",
                liste.bozukSatirSayisi() == 2 && liste.ucusBul("TK2000") == null);

        String mesaj = "Bu kodlu satir ucuslar.abg'de bozuk durumda; once dosyada duzeltin.";
        UcusNode yeni = new UcusNode("TK2000", "U1", "THY", "IST", "ESB", "08.12.2026", "10:00", "11:00");
        kontrol("K2: ucusEkleHatasi bozuk satiri soyler", mesaj.equals(liste.ucusEkleHatasi(yeni)));
        kontrol("K2: ucusEkle reddedildi", !liste.ucusEkle(yeni) && liste.ucusBul("TK2000") == null);
        kontrol("K2: yolcular.abg 40 satir kaldi", satirSayisi(yolcuYolu) == 40);
        kontrol("K2: ucuslar.abg degismedi", Arrays.equals(ucusOnce, Files.readAllBytes(ucusYolu)));

        UcusNode kucuk = new UcusNode(" tk2000 ", "U1", "THY", "IST", "ESB", "08.12.2026", "10:00", "11:00");
        kontrol("K2: kucuk harf ve bosluklu kod da reddedildi", !liste.ucusEkle(kucuk));
        UcusNode ikinci = new UcusNode("TK2001", "U1", "THY", "IST", "ESB", "08.12.2026", "10:00", "11:00");
        kontrol("K2: bozuk satirdaki kucuk harfli kod da eslesir", mesaj.equals(liste.ucusEkleHatasi(ikinci)));
        UcusNode baska = new UcusNode("TK2003", "U1", "THY", "IST", "ESB", "08.12.2026", "10:00", "11:00");
        kontrol("K2: baska kod eklenebilir", liste.ucusEkle(baska) && satirSayisi(yolcuYolu) == 40
                && satirVar(ucusYolu, bozukTk2000) && satirVar(ucusYolu, bozukKucuk));
    }

    // ikinci denetim: yalniz ";" iceren bos satir (Excel) bozuk sayilir ama gecerli ekleme cokmemeli
    static void bosAlanliBozukSatirEklemeyiBozmaz() throws IOException {
        temizle();
        yaz(ucusYolu, ";;;;;;;;\n;\n" + satir("TK2002", "ZAMANINDA") + "\n");
        UcusBagliListe liste = yukle();
        UcusNode yeni = new UcusNode("TK9999", "U1", "THY", "IST", "ESB", "08.12.2026", "10:00", "11:00");
        boolean eklendi;
        try {
            eklendi = liste.ucusEkle(yeni);
        } catch (RuntimeException e) {
            eklendi = false; // eski kod ArrayIndexOutOfBoundsException atiyordu
        }
        kontrol("bos alanli bozuk satir varken gecerli ucus eklenir, istisna yok",
                eklendi && liste.ucusBul("TK9999") != null && liste.bozukSatirSayisi() == 2);
        kontrol("bos alanli bozuk satirlar dosyada korunur", satirVar(ucusYolu, ";;;;;;;;") && satirVar(ucusYolu, ";"));
    }

    // Y1: yolcular.abg okunamazsa uyari verilir, dosyaya hic yazilmaz, ekleme BASARILI demez
    static void y1YolcuDosyasiOkunamaz() throws IOException {
        temizle();
        yaz(ucusYolu, satir("Y1", "ZAMANINDA") + "\n" + satir("Y2", "ZAMANINDA") + "\n");
        byte[] baytlar = (yolcuSatiri("10000000001", "1A", "Y1") + "\n" + yolcuSatiri("10000000002", "1A", "Y2") + "\n")
                .getBytes(StandardCharsets.UTF_8);
        baytlar[15] = (byte) 0xFF; // ad alaninda gecersiz UTF-8 bayti
        Files.write(yolcuYolu, baytlar);

        UcusBagliListe liste = yukle();
        String hata = DosyaYoneticisi.yolcuDosyaHatasi();
        kontrol("Y1: yolcuDosyaHatasi dolu ve dosya adini soyluyor", hata != null && hata.contains("yolcular.abg"));
        kontrol("Y1: ucus dosyasi sorunsuz", liste.dosyaHatasi() == null && liste.ucusBul("Y1") != null);
        kontrol("Y1: yolcu eklemesi KAYIT_HATASI",
                liste.ucusBul("Y1").yolcular.yolcuEkleDetayli("10000000009", "Yeni", "BLT-9", "2B", "Y1")
                == airbridge.datastructures.YolcuBagliListe.EklemeSonucu.KAYIT_HATASI
                && liste.ucusBul("Y1").yolcular.yolcuSayisi() == 0);
        kontrol("Y1: yolcuyuDosyayaEkle false",
                !DosyaYoneticisi.yolcuyuDosyayaEkle(new YolcuNode("10000000008", "Ad", "BLT-8", "3C", "Y1")));
        kontrol("Y1: ucus silinince yolcu dosyasina dokunulmadi",
                liste.ucusSil("Y2") && Arrays.equals(baytlar, Files.readAllBytes(yolcuYolu)));
        UcusNode yeni = new UcusNode("Y3", "U1", "THY", "IST", "ESB", "08.12.2026", "10:00", "11:00");
        kontrol("Y1: ucus eklenince yolcu dosyasina dokunulmadi",
                liste.ucusEkle(yeni) && Arrays.equals(baytlar, Files.readAllBytes(yolcuYolu)));
        kontrol("Y1: .tmp kalmadi", tmpYok());

        yaz(yolcuYolu, yolcuSatiri("10000000001", "1A", "Y1") + "\n");
        UcusBagliListe duzelmis = yukle();
        kontrol("Y1: dosya duzelince yolcuDosyaHatasi null ve yolcu geldi",
                DosyaYoneticisi.yolcuDosyaHatasi() == null && duzelmis.ucusBul("Y1").yolcular.yolcuSayisi() == 1);
    }

    // ORTA 3: cakisma yuzunden yuklenmeyen yolcu satiri sayilir, dosyada kalir, silmede gitmez
    static void orta3CakisanYolcuSatirlari() throws IOException {
        temizle();
        yaz(ucusYolu, satir("C1", "ZAMANINDA") + "\n");
        String gorunen = yolcuSatiri("10000000001", "1A", "C1");
        String ayniKoltuk = yolcuSatiri("10000000002", "1A", "C1");
        String ayniKisi = yolcuSatiri("10000000001", "2B", "C1");
        String alanEksik = "10000000003;Ad Soyad;BLT-3;3C";
        String yetim = yolcuSatiri("10000000004", "1A", "YOKUCUS");
        String icerik = gorunen + "\n" + ayniKoltuk + "\n" + ayniKisi + "\n" + alanEksik + "\n" + yetim + "\n";
        yaz(yolcuYolu, icerik);

        UcusBagliListe liste = yukle();
        kontrol("ORTA3: yalniz ilk yolcu yuklendi", liste.ucusBul("C1").yolcular.yolcuSayisi() == 1);
        kontrol("ORTA3: cakisan ve bozuk satirlar sayildi (yetim sayilmaz)", liste.bozukYolcuSatirSayisi() == 3);
        kontrol("ORTA3: yukleme dosyayi degistirmedi", oku(yolcuYolu).equals(icerik));

        kontrol("ORTA3: gorunen yolcu silindi", liste.ucusBul("C1").yolcular.yolcuSil("10000000001"));
        kontrol("ORTA3: yalniz gorunen yolcunun satiri gitti", !satirVar(yolcuYolu, gorunen)
                && satirVar(yolcuYolu, ayniKoltuk) && satirVar(yolcuYolu, ayniKisi)
                && satirVar(yolcuYolu, alanEksik) && satirVar(yolcuYolu, yetim) && satirSayisi(yolcuYolu) == 4);

        yaz(yolcuYolu, gorunen + "\n");
        kontrol("ORTA3: temiz dosyada sayac 0", yukle().bozukYolcuSatirSayisi() == 0);
    }

    // ORTA 2: ucuslar.abg yazilamazsa silinen ucus listeye geri baglanir, false doner
    static void orta2SilmeYazilamazsaGeriAlinir() throws IOException {
        temizle();
        yaz(ucusYolu, satir("S1", "ZAMANINDA") + "\n" + satir("S2", "ZAMANINDA") + "\n" + satir("S3", "ZAMANINDA") + "\n");
        String s2Yolcu = yolcuSatiri("10000000001", "1A", "S2");
        yaz(yolcuYolu, s2Yolcu + "\n");
        UcusBagliListe liste = yukle();
        UcusNode s1 = liste.ucusBul("S1");
        UcusNode s2 = liste.ucusBul("S2");

        DosyaYoneticisi.ucusDosyasiniDegistir(dizin.resolve("olmayan-klasor").resolve("ucuslar.abg"));
        try {
            kontrol("ORTA2: ortadaki ucus yazilamayinca false", !liste.ucusSil("S2"));
            kontrol("ORTA2: ortadaki ucus ayni yerine geri baglandi", liste.ucusBul("S2") == s2
                    && s1.next == s2 && s2.next == liste.ucusBul("S3") && ucusSayisi(liste) == 3);
            kontrol("ORTA2: bastaki ucus yazilamayinca false ve basta", !liste.ucusSil("S1")
                    && liste.getHead() == s1 && ucusSayisi(liste) == 3);
            kontrol("ORTA2: sondaki ucus yazilamayinca false ve sonda", !liste.ucusSil("S3")
                    && liste.ucusBul("S3") != null && ucusSayisi(liste) == 3);
            kontrol("ORTA2: basarisiz silmede yolcu satiri duruyor", satirVar(yolcuYolu, s2Yolcu));
        } finally {
            DosyaYoneticisi.ucusDosyasiniDegistir(ucusYolu);
        }
        kontrol("ORTA2: dosya yazilabilince silme basarili",
                liste.ucusSil("S2") && liste.ucusBul("S2") == null && !satirVar(yolcuYolu, s2Yolcu));
    }

    // ORTA 4: Turkce yerelde "I".toLowerCase() noktasiz i verir; rota aramasi yine bulmali
    static void orta4TurkceYereldeRotaAramasi() throws IOException {
        temizle();
        yaz(ucusYolu, "R1;U1;THY;IST - Istanbul;MLX - Malatya;08.12.2026;10:00;11:00;ZAMANINDA\n");
        UcusBagliListe liste = yukle();

        java.util.Locale eskiYerel = java.util.Locale.getDefault();
        java.io.PrintStream eskiCikti = System.out;
        java.io.ByteArrayOutputStream tampon = new java.io.ByteArrayOutputStream();
        try {
            java.util.Locale.setDefault(java.util.Locale.forLanguageTag("tr-TR"));
            System.setOut(new java.io.PrintStream(tampon, true, StandardCharsets.UTF_8));
            liste.rotayaGoreAra("istanbul", "malatya");
            liste.rotayaGoreAra("ISTANBUL", "MALATYA");
        } finally {
            System.setOut(eskiCikti);
            java.util.Locale.setDefault(eskiYerel);
        }
        String cikti = tampon.toString(StandardCharsets.UTF_8);
        kontrol("ORTA4: tr-TR yerelde kucuk ve buyuk harfle bulundu",
                cikti.split("R1 - ", -1).length == 3 && !cikti.contains("bulunamadi"));
    }
}
