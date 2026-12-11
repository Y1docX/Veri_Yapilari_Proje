package airbridge;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;
import airbridge.model.Oturum;

// KullaniciYoneticisi'ni elle kontrol eden test. Gercek hesaplar.abg'ye dokunmaz, gecici klasor kullanir.
// Calistirma: javac -d out -sourcepath src test/airbridge/KullaniciYoneticisiTest.java && java -cp out airbridge.KullaniciYoneticisiTest
public class KullaniciYoneticisiTest {
    static int hataSayisi = 0;
    static int testSayisi = 0;

    static final String AD = "Ayşe Yılmaz";
    static final String EPOSTA = "ayse.yilmaz@airbridge.com";
    static final String SIFRE = "Gokyuzu2026!";

    static void kontrol(String ad, boolean sonuc) {
        testSayisi++;
        System.out.println((sonuc ? "GECTI  " : "KALDI  ") + ad);
        if (!sonuc) {
            hataSayisi++;
        }
    }

    // test icin elle ilerletilen saat
    static final long[] ZAMAN = {1_000_000};

    static KullaniciYoneticisi yeni(Path dosya) {
        return new KullaniciYoneticisi(dosya, () -> ZAMAN[0]);
    }

    public static void main(String[] args) throws IOException {
        Path klasor = Files.createTempDirectory("hesap-test");
        epostaTestleri();
        adTestleri();
        sifreTestleri();
        gucTestleri();
        // kilit tablosu static (tum ekranlarda ortak): gruplar birbirini etkilemesin
        KullaniciYoneticisi.kilitleriSifirla();
        kayitGirisTestleri(klasor.resolve("h1.abg"));
        KullaniciYoneticisi.kilitleriSifirla();
        dosyaTestleri(klasor);
        KullaniciYoneticisi.kilitleriSifirla();
        eszamanliTestleri(klasor.resolve("h4.abg"));
        KullaniciYoneticisi.kilitleriSifirla();
        unicodeKayitTestleri(klasor.resolve("h5.abg"));
        KullaniciYoneticisi.kilitleriSifirla();
        kilitTestleri(klasor.resolve("h3.abg"));
        KullaniciYoneticisi.kilitleriSifirla();
        kilitTablosuTestleri(klasor.resolve("h6.abg"));
        KullaniciYoneticisi.kilitleriSifirla();
        kilitAtlatmaTestleri(klasor.resolve("h8.abg"));
        KullaniciYoneticisi.kilitleriSifirla();
        kurtarmaTestleri(klasor);
        KullaniciYoneticisi.kilitleriSifirla();
        sifreDegistirTestleri(klasor);
        oturumTestleri();
        klasoruSil(klasor);

        System.out.println();
        System.out.println("Toplam: " + testSayisi + ", gecen: " + (testSayisi - hataSayisi) + ", kalan: " + hataSayisi);
        if (hataSayisi > 0) {
            System.exit(1);
        }
    }

    static void epostaTestleri() {
        String[] gecerli = {"ali@airbridge.com", "Ali.Veli@AirBridge.COM", "a_b%c+d-e@alt.alan.com.tr",
                "x@a-b.co", "  bosluklu.kenar@ornek.com  "};
        for (String e : gecerli) {
            kontrol("gecerli e-posta: [" + e + "]", KullaniciYoneticisi.epostaHatasi(e) == null);
        }
        kontrol("buyuk harfli e-posta kucuge normallesir",
                KullaniciYoneticisi.epostaNormallestir(" Ali.Veli@AirBridge.COM ").equals("ali.veli@airbridge.com"));

        String[][] gecersiz = {
                {"", "boş"},
                {"ali veli@x.com", "boşluk"},
                {"ali;veli@x.com", "';'"},
                {"ali@x.com;admin", "';'"},
                {"ağa@x.com", "'ğ' yerine 'g'"},
                {"ali@şirket.com", "'ş' yerine 's'"},
                {"ali@@x.com", "yalnızca bir '@'"},
                {"ali@x@y.com", "yalnızca bir '@'"},
                {"alix.com", "'@' işareti olmalı"},
                {".ali@x.com", "nokta ile başlayamaz"},
                {"ali.@x.com", "nokta ile başlayamaz"},
                {"ali..veli@x.com", "art arda iki nokta"},
                {"ali@x..com", "art arda iki nokta"},
                {"ali@x.c", "en az 2 harf"},
                {"ali@x.c0m", "en az 2 harf"},
                {"ali@xcom", "en az bir nokta"},
                {"@x.com", "kullanıcı adı olmalı"},
                {"ali@", "alan adı olmalı"},
                {"ali@-x.com", "tire ile"},
                {"ali@x_y.com", "'_'"},
                {"ali\nveli@x.com", "satır sonu"},
                {"ali@x.com\u0007", "kontrol"},
                {"ali😀@x.com", "geçersiz karakter"},
        };
        for (String[] t : gecersiz) {
            String m = KullaniciYoneticisi.epostaHatasi(t[0]);
            kontrol("gecersiz e-posta [" + t[0].replace("\n", "\\n") + "] -> " + m, m != null && m.contains(t[1]));
        }
        String uzun = "a".repeat(64) + "@" + "b".repeat(32) + ".com"; // 101 karakter
        kontrol("101 karakterlik e-posta reddedilir (" + uzun.length() + ")",
                uzun.length() == 101 && KullaniciYoneticisi.epostaHatasi(uzun).contains("100"));
        String yerel65 = "a".repeat(65) + "@x.com";
        kontrol("65 karakterlik yerel kisim reddedilir", KullaniciYoneticisi.epostaHatasi(yerel65).contains("64"));
    }

    static void adTestleri() {
        String[] gecerli = {"Ayşe Yılmaz", "Çağrı Öztürk", "Ali O'Neil", "Mehmet Ali Kaya-Demir",
                "Dr. Ahmet Şen", "  Zeynep    Kaya  ", "İsmail Ünlü"};
        for (String a : gecerli) {
            kontrol("gecerli ad: [" + a + "]", KullaniciYoneticisi.adHatasi(a) == null);
        }
        kontrol("ardisik bosluk teke iner",
                KullaniciYoneticisi.adNormallestir("  Zeynep    Kaya  ").equals("Zeynep Kaya"));
        String[][] gecersiz = {
                {"", "boş"},
                {"Ayşe", "soyadınızı"},
                {"Ali 2Veli", "rakam"},
                {"Ali Veli😀", "'😀'"},
                {"Ali;Veli Kaya", "';'"},
                {"Ali\tVeli", "kontrol"},
                {"-Ali Veli", "harfle başlamalı"},
                {"Ali @Veli", "'@'"},
                {"Ali <Veli>", "'<'"},
                {"A".repeat(25) + " " + "B".repeat(25), "50"},
                {"ㅤㅤ ㅤㅤ", "yalnız Latin harfleri"},  // gorunmez Hangul dolgu harfi
                {"Aliㅤ Veli", "U+3164"},
                {"Иван Петров", "yalnız Latin harfleri"},
                {"محمد علي", "yalnız Latin harfleri"},
                {"Αλέξης Παππάς", "yalnız Latin harfleri"},
        };
        for (String[] t : gecersiz) {
            String m = KullaniciYoneticisi.adHatasi(t[0]);
            kontrol("gecersiz ad [" + t[0] + "] -> " + m, m != null && m.contains(t[1]));
        }
        // ayrisik (NFD) yazim: macOS klavyesi "ş"yi s + U+0327 diye gonderebilir
        kontrol("NFD 'René Kaya' gecerli", KullaniciYoneticisi.adHatasi("René Kaya") == null);
        kontrol("NFD 'Şule Çakır' gecerli", KullaniciYoneticisi.adHatasi("Şule Çakır") == null);
        kontrol("NFD ad NFC'ye cevrilir",
                KullaniciYoneticisi.adNormallestir("René Kaya").equals("René Kaya"));
    }

    static void sifreTestleri() {
        kontrol("gecerli sifre", KullaniciYoneticisi.sifreHatasi(SIFRE, EPOSTA, AD) == null);
        kontrol("Turkce harfli gecerli sifre", KullaniciYoneticisi.sifreHatasi("Çiçekbahçe42", EPOSTA, AD) == null);
        kontrol("tum izinli ozel karakterler gecerli",
                KullaniciYoneticisi.sifreHatasi("Ab1!@#$%^&*()_+-=.,?:~", EPOSTA, AD) == null);
        // sifre yalniz hash olarak saklanir: bosluk haric tum yazdirilabilir ASCII isaretler serbest
        String tumAscii = "Ab1!\"#$%&'()*+,-./:;<=>?@[\\]^_`{|}~";
        kontrol("tum yazdirilabilir ASCII isaretler gecerli", KullaniciYoneticisi.sifreHatasi(tumAscii, EPOSTA, AD) == null);
        int reddedilenAscii = 0;
        for (char c = '!'; c <= '~'; c++) {
            if (KullaniciYoneticisi.sifreKarakterHatasi("Abc" + c) != null) reddedilenAscii++;
        }
        kontrol("'!'..'~' arasi 94 karakterin hicbiri reddedilmez", reddedilenAscii == 0);
        kontrol("';' iceren sifre gecerli", KullaniciYoneticisi.sifreHatasi("Abcdef;123", EPOSTA, AD) == null);
        kontrol("NFD sifre (S + U+0327) gecerli", KullaniciYoneticisi.sifreHatasi("Şifreli2026x", EPOSTA, AD) == null);
        String[][] gecersiz = {
                {"Abcde12", "en az 8"},
                {"Abc def123", "boşluk"},
                {"Abc def123", "boşluk"},   // bolunmez bosluk
                {"Abcdef€123", "'€'"},
                {"Abcdef€123", "İzin verilenler: Latin harfleri, rakamlar ve ! \" #"},
                {"Abcdefㅤ123", "yalnız Latin harfleri"},
                {"Abcdefж123", "yalnız Latin harfleri"},
                {"Abcdef\u0001123", "kontrol"},
                {"Abcdef\u200B123", "kontrol"},  // gorunmez bicim karakteri
                {"Abcdef😀123", "emoji"},
                {"abcdef123", "büyük harf"},
                {"ABCDEF123", "küçük harf"},
                {"Abcdefghi", "rakam"},
                {"Password1", "yaygın"},
                {"qWERTY123", "yaygın"},
                {"Admin123", "yaygın"},
                {"Xayse.yilmaz9", "kullanıcı adını"},
                {"Yilmaz2026x", "adınızı"},
                {"Ab1" + "x".repeat(62), "en fazla 64"},
        };
        for (String[] t : gecersiz) {
            String m = KullaniciYoneticisi.sifreHatasi(t[0], EPOSTA, "Ayşe Yilmaz");
            kontrol("gecersiz sifre [" + t[0].replace("\u0001", "\\u0001").replace("\u200B", "\\u200B")
                    + "] -> " + m, m != null && m.contains(t[1]));
        }
        String s64 = "Ab1" + "x".repeat(61);
        kontrol("64 karakter sifre kabul edilir", s64.length() == 64 && KullaniciYoneticisi.sifreHatasi(s64, EPOSTA, AD) == null);

        // Turkce I: I, ı, İ, i ayni sayilir; aksanlar da katlanir (ş = s)
        String[] isilSifreleri = {"IŞIL2024ab", "Isil2024ab", "işil2024AB", "XİŞİL2024a"};
        for (String s : isilSifreleri) {
            String m = KullaniciYoneticisi.sifreHatasi(s, "x@y.com", "Işıl Arı");
            kontrol("'Işıl Arı' adiyla [" + s + "] reddedilir -> " + m, m != null && m.contains("adınızı"));
        }
        String m = KullaniciYoneticisi.sifreHatasi("Xışıl2024A", "isil@x.com", "Ali Veli");
        kontrol("e-posta 'isil' ile [Xışıl2024A] reddedilir -> " + m, m != null && m.contains("kullanıcı adını"));
        kontrol("ILKER AK adiyla [Xilker2024a] reddedilir",
                KullaniciYoneticisi.sifreHatasi("Xilker2024a", "x@y.com", "İLKER AK") != null);
        kontrol("'Işıl Arı' adiyla ilgisiz sifre gecerli",
                KullaniciYoneticisi.sifreHatasi("Gokyuzu2026!", "isil@x.com", "Işıl Arı") == null);

        kontrol("sifre tekrar eslesir", KullaniciYoneticisi.tekrarHatasi(SIFRE, SIFRE) == null);
        kontrol("NFD ve NFC tekrar eslesir", KullaniciYoneticisi.tekrarHatasi("Şifreli2026x", "Şifreli2026x") == null);
        kontrol("sifre tekrar eslesmez", KullaniciYoneticisi.tekrarHatasi(SIFRE, SIFRE + "x").contains("eşleşmiyor"));
        kontrol("sifre tekrar bos", KullaniciYoneticisi.tekrarHatasi(SIFRE, "").contains("boş"));
    }

    static void gucTestleri() {
        kontrol("zayif sifre gucu 0", KullaniciYoneticisi.sifreGucu("abcdefgh") == 0);
        kontrol("yaygin sifre gucu 0", KullaniciYoneticisi.sifreGucu("Password1") == 0);
        kontrol("orta sifre gucu 1", KullaniciYoneticisi.sifreGucu("Ucaklar42") == 1);
        kontrol("guclu sifre gucu 2", KullaniciYoneticisi.sifreGucu("Gokyuzu-2026!") == 2);
        // zorunlu kurallardan biri bozuksa gosterge Zayif olmali (reddedilen sifre "Orta" gorunmesin)
        String[] kuralBozuk = {"abcdefgh1!", "ABCDEFGH1!", "Abcdefghij!", "Ab1!", "Abcdef 123!x", "Abcdef€123!x",
                "Ab1!" + "x".repeat(61)};
        for (String s : kuralBozuk) {
            kontrol("kurali bozuk [" + s + "] gucu 0", KullaniciYoneticisi.sifreGucu(s) == 0);
        }
        kontrol("12+ ama ozel karaktersiz gucu 1", KullaniciYoneticisi.sifreGucu("Gokyuzu20261") == 1);
        kontrol("adi iceren 12+ sifre arayuzde 0",
                KullaniciYoneticisi.sifreGucu("Yilmaz-2026!x", EPOSTA, AD) == 0);
        kontrol("ayni sifre baska adla 2", KullaniciYoneticisi.sifreGucu("Yilmaz-2026!x", "ali@x.com", "Zeynep Ak") == 2);
        kontrol("e-posta adini iceren sifre arayuzde 0",
                KullaniciYoneticisi.sifreGucu("Xayse.yilmaz9!", EPOSTA, "Ali Veli") == 0);
    }

    static void kayitGirisTestleri(Path dosya) throws IOException {
        KullaniciYoneticisi y = yeni(dosya);
        kontrol("baslangicta hesap yok", y.hesapSayisi() == 0 && !Files.exists(dosya));
        kontrol("kayit: gecersiz ilk hata doner",
                y.hesapOlustur("Ayşe", EPOSTA, SIFRE, SIFRE).contains("soyadınızı"));
        kontrol("kayit: eslesmeyen tekrar", y.hesapOlustur(AD, EPOSTA, SIFRE, "Baska2026!").contains("eşleşmiyor"));
        kontrol("gecersiz kayit dosya olusturmaz", !Files.exists(dosya));
        kontrol("kayit basarili", y.hesapOlustur(AD, "  Ayse.Yilmaz@AirBridge.com ", SIFRE, SIFRE) == null);
        kontrol("hesap sayisi 1", y.hesapSayisi() == 1);
        kontrol("ayni e-posta (farkli harf) ikinci kez kaydedilemez",
                KullaniciYoneticisi.HATA_ZATEN_VAR.equals(y.hesapOlustur("Başka Kişi", "AYSE.YILMAZ@airbridge.com", "Ucaklar2026!", "Ucaklar2026!")));
        // ş -> s katlamasi: "Başka" adi "Baska2026!" sifresinde de yakalanir
        kontrol("'Başka Kişi' adiyla 'Baska2026!' reddedilir",
                KullaniciYoneticisi.sifreHatasi("Baska2026!", "b@x.com", "Başka Kişi").contains("adınızı"));
        kontrol("giris: dogru bilgiler normal e-postayi doner", EPOSTA.equals(y.girisYap(EPOSTA, SIFRE)));
        kontrol("giris: buyuk harfli e-posta ile de girer", EPOSTA.equals(y.girisYap("AYSE.Yilmaz@AIRBRIDGE.com ", SIFRE)));
        kontrol("giris: bos alan ayri mesaj", y.girisYap("", "") == null && y.sonHata().contains("boş"));
        kontrol("giris: bos sifre ayri mesaj", y.girisYap(EPOSTA, "") == null && y.sonHata().contains("Şifre boş"));
        kontrol("giris: yanlis sifre genel mesaj",
                y.girisYap(EPOSTA, "Yanlis2026!") == null && KullaniciYoneticisi.HATA_GENEL.equals(y.sonHata()));
        kontrol("giris: olmayan hesap ayni genel mesaj",
                y.girisYap("yok@airbridge.com", SIFRE) == null && KullaniciYoneticisi.HATA_GENEL.equals(y.sonHata()));
        kontrol("giris: sifre buyuk/kucuk harf duyarli", y.girisYap(EPOSTA, SIFRE.toLowerCase()) == null);

        String icerik = Files.readString(dosya, StandardCharsets.UTF_8);
        String[] satirlar = icerik.split("\n");
        String[] alan = satirlar[0].split(";", -1);
        kontrol("dosyada tek satir", satirlar.length == 1);
        // yeni hesap kurtarma kodu ozetiyle 8 alanli yazilir (6 alanli eski satir da okunur, bkz. kurtarmaTestleri)
        kontrol("satir 8 alanli ve bicimi dogru", alan.length == 8 && alan[0].equals("HESAP")
                && alan[1].equals(EPOSTA) && alan[2].equals(AD) && Integer.parseInt(alan[3]) >= 100_000
                && alan[4].length() == 32 && alan[5].length() == 64 && alan[6].length() == 32 && alan[7].length() == 64);
        kontrol("dosyada duz metin sifre yok", !icerik.contains(SIFRE) && !icerik.toLowerCase().contains(SIFRE.toLowerCase()));
        kontrol("gecici dosya kalmadi", !Files.exists(dosya.resolveSibling(dosya.getFileName() + ".tmp")));

        // ';' ve satir sonu enjeksiyonu: dosya bozulmamali
        y.hesapOlustur("Kötü;Niyet x", "kotu@x.com", SIFRE, SIFRE);
        y.hesapOlustur("Kötü Niyet", "kotu@x.com;HESAP;a", SIFRE, SIFRE);
        y.hesapOlustur("Kötü\nHESAP;x Niyet", "kotu2@x.com", SIFRE, SIFRE);
        kontrol("enjeksiyon denemeleri kayit eklemedi", y.hesapSayisi() == 1
                && Files.readString(dosya, StandardCharsets.UTF_8).split("\n").length == 1);
        // sifre dosyaya yalniz hash olarak gider: ';' ve '\' iceren sifre artik gecerli ve bicimi bozmaz
        String isaretliSifre = "Ab1;HESAP;x\\";
        kontrol("';' iceren sifreyle kayit", y.hesapOlustur("Kötü Niyet", "kotu@x.com", isaretliSifre, isaretliSifre) == null);
        String[] iki = Files.readString(dosya, StandardCharsets.UTF_8).split("\n");
        kontrol("dosyada 2 satir, ikisi de 8 alanli, sifre yok", iki.length == 2 && iki[0].split(";", -1).length == 8
                && iki[1].split(";", -1).length == 8 && !iki[1].contains("HESAP;x"));
        kontrol("';' iceren sifreyle giris", "kotu@x.com".equals(y.girisYap("kotu@x.com", isaretliSifre)));

        kontrol("ucuncu hesap eklenir", y.hesapOlustur("Mehmet Öz", "mehmet@ornek.com.tr", "Ucaklar42x", "Ucaklar42x") == null);
        KullaniciYoneticisi y2 = yeni(dosya);
        kontrol("yeniden yukleyince hesaplar duruyor", y2.hesapSayisi() == 3);
        kontrol("yeniden yuklenen hesapla giris", "mehmet@ornek.com.tr".equals(y2.girisYap("Mehmet@Ornek.com.tr", "Ucaklar42x")));
    }

    static void dosyaTestleri(Path klasor) throws IOException {
        // bozuk satirlar atlanir, saglam satir okunur
        Path d = klasor.resolve("h2.abg");
        KullaniciYoneticisi y = yeni(d);
        y.hesapOlustur(AD, EPOSTA, SIFRE, SIFRE);
        String saglam = Files.readString(d, StandardCharsets.UTF_8);
        String bozuk = "cop satir\n"
                + "HESAP;eksik;alan\n"
                + "HESAP;x@y.com;Ali Veli;abc;00;00\n"
                + "HESAP;x@y.com;Ali Veli;120000;zz;zz\n"
                + "HESAP;x@y.com;Ali Veli;5;" + "0".repeat(32) + ";" + "0".repeat(64) + "\n"
                + "HESAP;X@Y.COM;Ali Veli;120000;" + "0".repeat(32) + ";" + "0".repeat(64) + "\n"
                + "\n" + saglam;
        Files.writeString(d, bozuk, StandardCharsets.UTF_8);
        KullaniciYoneticisi y2 = yeni(d);
        kontrol("bozuk satirlar atlanir, saglam hesap kalir", y2.hesapSayisi() == 1 && y2.dosyaHatasi() == null);
        kontrol("bozuk satirlara ragmen giris calisir", EPOSTA.equals(y2.girisYap(EPOSTA, SIFRE)));
        kontrol("bozuk satirlu dosyada yeni kayit", y2.hesapOlustur("Mehmet Kaya", "mehmet@x.com", SIFRE, SIFRE) == null);
        String sonra = Files.readString(d, StandardCharsets.UTF_8);
        boolean hepsiDuruyor = true;
        for (String s : bozuk.split("\n")) {
            if (!s.isEmpty() && !sonra.contains(s)) hepsiDuruyor = false;
        }
        kontrol("kayit sonrasi bozuk satirlarin hepsi dosyada aynen duruyor", hepsiDuruyor && sonra.contains("mehmet@x.com"));

        // ortasinda bozuk (hash'i yarim kalmis) satir olan dosya
        Path orta = klasor.resolve("orta.abg");
        KullaniciYoneticisi yo = yeni(orta);
        yo.hesapOlustur(AD, EPOSTA, SIFRE, SIFRE);
        yo.hesapOlustur("Mehmet Kaya", "mehmet@x.com", SIFRE, SIFRE);
        String[] iki = Files.readString(orta, StandardCharsets.UTF_8).split("\n");
        String yarim = iki[1].substring(0, iki[1].length() - 10); // hash'in sonu kopmus
        Files.writeString(orta, iki[0] + "\n" + yarim + "\n" + "HESAP;zeynep@x.com;Zeynep Ak\n", StandardCharsets.UTF_8);
        yo = yeni(orta);
        kontrol("ortada yarim satir: saglam hesap yuklenir", yo.hesapSayisi() == 1);
        yo.hesapOlustur("Ali Veli", "ali@x.com", SIFRE, SIFRE);
        String ortaSonra = Files.readString(orta, StandardCharsets.UTF_8);
        kontrol("yarim ve kopuk satirlar kayit sonrasi dosyada", ortaSonra.contains(yarim + "\n")
                && ortaSonra.contains("HESAP;zeynep@x.com;Zeynep Ak\n") && ortaSonra.contains("ali@x.com"));
        kontrol("yeniden yukleyince 2 saglam hesap", yeni(orta).hesapSayisi() == 2);

        // TUM satirlari gecersiz dosya: ilk kayit eski satirlari silmemeli
        Path tumBozuk = klasor.resolve("tum-bozuk.abg");
        String eskiSatirlar = iki[0].replace(AD, "Ayşe Yılmaz2") + "\n" + yarim + "\n";
        Files.writeString(tumBozuk, eskiSatirlar, StandardCharsets.UTF_8);
        KullaniciYoneticisi yt = yeni(tumBozuk);
        kontrol("tum satirlar gecersiz: hesap yok, dosya hatasi yok", yt.hesapSayisi() == 0 && yt.dosyaHatasi() == null);
        kontrol("tum satirlar gecersiz: ilk kayit yapilir", yt.hesapOlustur("Ali Veli", "ali@x.com", SIFRE, SIFRE) == null);
        kontrol("tum satirlar gecersiz: eski satirlar kayit sonrasi duruyor",
                Files.readString(tumBozuk, StandardCharsets.UTF_8).endsWith(eskiSatirlar));

        // Not Defteri gibi editorlerin ekledigi BOM ve Windows satir sonu
        Path bom = klasor.resolve("bom.abg");
        Files.writeString(bom, "﻿" + iki[0] + "\r\n" + iki[1] + "\r\n", StandardCharsets.UTF_8);
        KullaniciYoneticisi yb = yeni(bom);
        kontrol("BOM'lu dosyada ilk hesap da yuklenir", yb.hesapSayisi() == 2 && EPOSTA.equals(yb.girisYap(EPOSTA, SIFRE)));
        yb.hesapOlustur("Ali Veli", "ali@x.com", SIFRE, SIFRE);
        byte[] bomSonra = Files.readAllBytes(bom);
        String bomMetin = new String(bomSonra, StandardCharsets.UTF_8);
        kontrol("yazarken BOM yazilmaz, 3 hesap da dosyada", (bomSonra[0] & 0xFF) != 0xEF
                && bomMetin.contains(EPOSTA) && bomMetin.contains("mehmet@x.com") && bomMetin.contains("ali@x.com"));

        // UTF-8 olmayan baytlar: dosya okunamaz, uzerine yazilmaz
        Path okunamaz = klasor.resolve("bozuk-utf8.abg");
        byte[] ham = {'H', 'E', 'S', 'A', 'P', ';', (byte) 0xC3, (byte) 0x28, (byte) 0xFF, '\n'};
        Files.write(okunamaz, ham);
        KullaniciYoneticisi y3 = yeni(okunamaz);
        kontrol("okunamayan dosya hatasi bildirilir", y3.dosyaHatasi() != null && y3.dosyaHatasi().contains("okunamadı"));
        String sonuc = y3.hesapOlustur(AD, EPOSTA, SIFRE, SIFRE);
        kontrol("okunamayan dosyada kayit reddedilir", KullaniciYoneticisi.HATA_DOSYA.equals(sonuc));
        kontrol("okunamayan dosya degismedi", ayniBaytlar(ham, Files.readAllBytes(okunamaz)));
        kontrol("okunamayan dosyada giris de hata verir", y3.girisYap(EPOSTA, SIFRE) == null
                && KullaniciYoneticisi.HATA_DOSYA.equals(y3.sonHata()));
    }

    static boolean ayniBaytlar(byte[] a, byte[] b) {
        if (a.length != b.length) {
            return false;
        }
        for (int i = 0; i < a.length; i++) {
            if (a[i] != b[i]) return false;
        }
        return true;
    }

    // Ayni klasorde iki pencere (iki program) ayni dosyayi kullanir: biri digerinin kaydini silmemeli
    static void eszamanliTestleri(Path dosya) throws IOException {
        KullaniciYoneticisi a = yeni(dosya);
        KullaniciYoneticisi b = yeni(dosya);
        kontrol("A hesap acar", a.hesapOlustur(AD, EPOSTA, SIFRE, SIFRE) == null);
        kontrol("B (eski listeyle acilmis) hesap acar", b.hesapOlustur("Mehmet Kaya", "mehmet@x.com", SIFRE, SIFRE) == null);
        String icerik = Files.readString(dosya, StandardCharsets.UTF_8);
        kontrol("iki hesap da dosyada", icerik.contains(EPOSTA) && icerik.contains("mehmet@x.com"));
        kontrol("A, B'nin actigi hesapla girer", "mehmet@x.com".equals(a.girisYap("mehmet@x.com", SIFRE)));
        kontrol("B, A'nin actigi hesapla girer", EPOSTA.equals(b.girisYap(EPOSTA, SIFRE)));
        kontrol("B, A'nin e-postasiyla tekrar kayit acamaz",
                KullaniciYoneticisi.HATA_ZATEN_VAR.equals(b.hesapOlustur(AD, EPOSTA, SIFRE, SIFRE)));
        kontrol("A, ucuncu hesabi acinca B'ninki kalir", a.hesapOlustur("Zeynep Ak", "zeynep@x.com", SIFRE, SIFRE) == null
                && Files.readString(dosya, StandardCharsets.UTF_8).split("\n").length == 3);
    }

    // NFD (ayrisik) yazilan ad ve sifre NFC'ye cevrilip saklanir; giriste de ayni cevirme yapilir
    static void unicodeKayitTestleri(Path dosya) throws IOException {
        KullaniciYoneticisi y = yeni(dosya);
        String nfdSifre = "Şifreli2026x";
        kontrol("NFD ad ve sifreyle kayit", y.hesapOlustur("René Kaya", "rene@x.com", nfdSifre, nfdSifre) == null);
        kontrol("dosyaya NFC ad yazildi", Files.readString(dosya, StandardCharsets.UTF_8).contains(";René Kaya;"));
        kontrol("NFC sifreyle giris", "rene@x.com".equals(y.girisYap("rene@x.com", "Şifreli2026x")));
        kontrol("NFD sifreyle giris", "rene@x.com".equals(yeni(dosya).girisYap("rene@x.com", nfdSifre)));
        kontrol("Hangul dolgulu ad ile kayit reddedilir",
                y.hesapOlustur("ㅤㅤ ㅤㅤ", "dolgu@x.com", SIFRE, SIFRE).contains("Latin"));
    }

    static void kilitTestleri(Path dosya) {
        KullaniciYoneticisi y = yeni(dosya);
        y.hesapOlustur(AD, EPOSTA, SIFRE, SIFRE);
        y.hesapOlustur("Mehmet Kaya", "mehmet@x.com", SIFRE, SIFRE);
        for (int i = 0; i < 4; i++) {
            y.girisYap(EPOSTA, "Yanlis2026!");
        }
        kontrol("4 hatada kilit yok", y.kilitKalanSaniye(EPOSTA) == 0 && KullaniciYoneticisi.HATA_GENEL.equals(y.sonHata()));
        kontrol("basarili giris sayaci sifirlar", EPOSTA.equals(y.girisYap(EPOSTA, SIFRE)));
        for (int i = 0; i < 4; i++) {
            y.girisYap("yok@x.com", "Yanlis2026!");
        }
        y.girisYap(EPOSTA, "Yanlis2026!");
        kontrol("sayac e-posta bazli: baska e-postanin 4 hatasi sayilmaz",
                y.kilitKalanSaniye(EPOSTA) == 0 && y.kilitKalanSaniye("yok@x.com") == 0);
        y.girisYap("yok@x.com", "Yanlis2026!");
        kontrol("olmayan hesap da 5. hatada kilitlenir (hesap varligi sizmaz)", y.kilitKalanSaniye("yok@x.com") == 30
                && y.sonHata().contains("Çok fazla hatalı deneme"));
        for (int i = 0; i < 10; i++) {
            y.girisYap("", "Yanlis2026!");
            y.girisYap("ayse@şirket.com", "Yanlis2026!");
        }
        kontrol("bos/bozuk e-posta deneme hakkindan dusmez", y.kilitKalanSaniye(EPOSTA) == 0
                && y.sonHata().contains("Türkçe karakter"));
        for (int i = 0; i < 4; i++) {
            y.girisYap(EPOSTA, "Yanlis2026!");
        }
        kontrol("5. hatada kilit mesaji: " + y.sonHata(),
                y.kilitKalanSaniye(EPOSTA) == 30 && y.sonHata().contains("Çok fazla hatalı deneme") && y.sonHata().contains("30 sn"));
        kontrol("kilitliyken dogru sifre de reddedilir", y.girisYap(EPOSTA, SIFRE) == null && y.sonHata().contains("sn sonra"));
        kontrol("buyuk harfli yazim ayni kilide takilir",
                y.girisYap(" AYSE.Yilmaz@AIRBRIDGE.com", SIFRE) == null && y.sonHata().contains("sn sonra"));
        kontrol("baska e-posta kilitten etkilenmez", "mehmet@x.com".equals(y.girisYap("mehmet@x.com", SIFRE)));
        KullaniciYoneticisi yeniden = yeni(dosya);
        kontrol("yonetici yeniden kurulunca (cikis -> giris ekrani) kilit suruyor",
                yeniden.kilitKalanSaniye(EPOSTA) == 30 && yeniden.girisYap(EPOSTA, SIFRE) == null
                        && yeniden.sonHata().contains("30 sn"));
        ZAMAN[0] += 12_500;
        kontrol("kalan sure geri sayar (18 sn)", y.kilitKalanSaniye(EPOSTA) == 18 && y.girisYap(EPOSTA, SIFRE) == null
                && y.sonHata().contains("18 sn"));
        ZAMAN[0] += 17_500;
        kontrol("30 sn sonra kilit acilir", y.kilitKalanSaniye(EPOSTA) == 0 && EPOSTA.equals(y.girisYap(EPOSTA, SIFRE)));
        for (int i = 0; i < 4; i++) {
            y.girisYap(EPOSTA, "Yanlis2026!");
        }
        kontrol("kilit acildiktan sonra yeni 5 hak var", y.kilitKalanSaniye(EPOSTA) == 0);
        kontrol("bos/bozuk e-postada kalan sure 0", y.kilitKalanSaniye("") == 0 && y.kilitKalanSaniye(null) == 0
                && y.kilitKalanSaniye("ali@") == 0);
    }

    // Tablo en fazla 100 e-posta tutar; kilitli kayit, kilitsizlerden once atilmaz
    static void kilitTablosuTestleri(Path dosya) {
        KullaniciYoneticisi y = yeni(dosya);
        for (int i = 0; i < 5; i++) {
            y.girisYap("hedef@x.com", "Yanlis2026!");
        }
        for (int i = 0; i < 150; i++) {
            y.girisYap("deneme" + i + "@x.com", "Yanlis2026!");
        }
        kontrol("kilit tablosu en fazla 100 kayit (" + KullaniciYoneticisi.kilitKayitSayisi() + ")",
                KullaniciYoneticisi.kilitKayitSayisi() == 100);
        kontrol("150 baska e-posta denense de hedefin kilidi suruyor", y.kilitKalanSaniye("hedef@x.com") > 0);
    }

    // Denetim: kurbanin 4 hatasi, 100 baska e-postaya birer hata ile tablodan itilip sifirlanabiliyordu
    static void kilitAtlatmaTestleri(Path dosya) {
        KullaniciYoneticisi y = yeni(dosya);
        y.hesapOlustur(AD, EPOSTA, SIFRE, SIFRE);
        for (int i = 0; i < 4; i++) {
            y.girisYap(EPOSTA, "Yanlis2026!");
        }
        for (int tur = 0; tur < 3; tur++) {
            for (int i = 0; i < 100; i++) {
                y.girisYap("itici" + tur + "-" + i + "@x.com", "Yanlis2026!");
            }
        }
        kontrol("tablo dolu: kayit sayisi 100'u gecmez (" + KullaniciYoneticisi.kilitKayitSayisi() + ")",
                KullaniciYoneticisi.kilitKayitSayisi() == 100);
        y.girisYap(EPOSTA, "Yanlis2026!");
        kontrol("100 farkli e-posta x3 sonrasi kurbanin 5. hatasinda kilit: " + y.sonHata(),
                y.kilitKalanSaniye(EPOSTA) == 30 && y.sonHata().contains("Çok fazla hatalı deneme"));
        kontrol("kilitliyken dogru sifre reddedilir", y.girisYap(EPOSTA, SIFRE) == null);

        // tablo hatali kayitlarla doluyken yeni e-postalar ortak sayaca duser: 5 hatada kisa genel bekleme
        kontrol("tablo doluyken izlenmeyen yeni e-posta da genel beklemede: " + y.kilitKalanSaniye("yeni1@x.com"),
                y.kilitKalanSaniye("yeni1@x.com") > 0 && y.girisYap("yeni1@x.com", "Yanlis2026!") == null
                        && y.sonHata().contains("Çok fazla hatalı deneme"));
        ZAMAN[0] += KullaniciYoneticisi.KILIT_MS;
        kontrol("genel bekleme sure dolunca kalkar", y.kilitKalanSaniye("yeni2@x.com") == 0);
        kontrol("kurbanin kilidi biter, dogru sifreyle girer",
                y.kilitKalanSaniye(EPOSTA) == 0 && EPOSTA.equals(y.girisYap(EPOSTA, SIFRE)));
        y.girisYap("dolgu@x.com", "Yanlis2026!"); // basarili giris bir yer acti; tablo yeniden 100
        for (int i = 0; i < 4; i++) {
            y.girisYap("yeni" + (10 + i) + "@x.com", "Yanlis2026!");
        }
        kontrol("ortak sayac 4 hatada beklemez", y.kilitKalanSaniye("yeni20@x.com") == 0
                && KullaniciYoneticisi.kilitKayitSayisi() == 100);
        y.girisYap("yeni14@x.com", "Yanlis2026!");
        kontrol("ortak sayac 5. hatada genel bekleme verir: " + y.sonHata(),
                y.kilitKalanSaniye("yeni21@x.com") == 30 && y.sonHata().contains("Çok fazla hatalı deneme"));
        kontrol("izlenen kayit ortak beklemeden etkilenmez", y.kilitKalanSaniye("dolgu@x.com") == 0);
    }

    static final String KOD_BICIMI = "[A-HJ-NP-Z2-9]{4}(-[A-HJ-NP-Z2-9]{4}){3}";
    static final String YENI_SIFRE = "Bulutlar2027?";

    // satirin ilk 6 alani: kurtarma kodu olmayan eski bicim
    static String eskiBicim(String satir) {
        String[] p = satir.split(";", -1);
        return p[0] + ";" + p[1] + ";" + p[2] + ";" + p[3] + ";" + p[4] + ";" + p[5];
    }

    // Kurtarma kodu ve sifre sifirlama. Kod rastgele oldugu icin ekrana yazilmaz.
    static void kurtarmaTestleri(Path klasor) throws IOException {
        Path d = klasor.resolve("h7.abg");
        KullaniciYoneticisi y = yeni(d);
        kontrol("kurtarma: kayit basarili", y.hesapOlustur(AD, EPOSTA, SIFRE, SIFRE) == null);
        String kod = y.sonKurtarmaKodu();
        kontrol("kurtarma kodu XXXX-XXXX-XXXX-XXXX bicimli (I, O, 0, 1 yok)", kod != null && kod.matches(KOD_BICIMI));
        kontrol("sonKurtarmaKodu ikinci okumada null", y.sonKurtarmaKodu() == null);
        kontrol("basarisiz kayit kod uretmez",
                KullaniciYoneticisi.HATA_ZATEN_VAR.equals(y.hesapOlustur(AD, EPOSTA, SIFRE, SIFRE)) && y.sonKurtarmaKodu() == null);
        String icerik = Files.readString(d, StandardCharsets.UTF_8);
        String[] alan = icerik.strip().split(";", -1);
        kontrol("yeni satir 8 alanli (kurtarma salt 32 + hash 64 hex)",
                alan.length == 8 && alan[6].length() == 32 && alan[7].length() == 64 && !alan[6].equals(alan[4]));
        kontrol("dosyada duz kod (tireli/tiresiz) ve duz sifre yok", !icerik.contains(kod)
                && !icerik.contains(kod.replace("-", "")) && !icerik.contains(SIFRE));
        KullaniciYoneticisi y2 = yeni(d);
        kontrol("8 alanli satir yeniden yuklenir ve giris calisir", y2.hesapSayisi() == 1 && EPOSTA.equals(y2.girisYap(EPOSTA, SIFRE)));

        String tiresiz = kod.replace("-", "");
        kontrol("normallestir: kucuk harf + bosluk + tiresiz kabul",
                tiresiz.equals(KullaniciYoneticisi.kurtarmaKoduNormallestir(" " + kod.toLowerCase().replace("-", " ") + " ")));
        kontrol("normallestir: tireli kod tiresiz 16 karaktere iner", tiresiz.equals(KullaniciYoneticisi.kurtarmaKoduNormallestir(kod)));
        String[] gecersizKod = {null, "", "ABCD-EFGH-JKMN-PQR", "ABCD-EFGH-JKMN-PQRST", "ABCD-EFGH-JKMN-PQRI",
                "ABCD-EFGH-JKMN-PQR0", "ABCD-EFGH-JKMN-PQR1", "ABCD-EFGH-JKMN-PQRO", "ABCD;EFGH-JKMN-PQRS"};
        boolean hepsiNull = true;
        for (String g : gecersizKod) {
            if (KullaniciYoneticisi.kurtarmaKoduNormallestir(g) != null) hepsiNull = false;
        }
        kontrol("normallestir: eksik/fazla/I-O-0-1/';' iceren kod null", hepsiNull);

        // yeni sifre kurallari koddan once bakilir ve kilide sayilmaz
        for (int i = 0; i < 6; i++) {
            y.sifreSifirla(EPOSTA, "AAAA-AAAA-AAAA-AAAA", "kisa", "kisa");
        }
        kontrol("sifirlama: kisa yeni sifre kural mesaji, kilit yok",
                y.sifreSifirla(EPOSTA, "AAAA-AAAA-AAAA-AAAA", "kisa", "kisa").contains("en az 8") && y.kilitKalanSaniye(EPOSTA) == 0);
        kontrol("sifirlama: tekrar eslesmez",
                y.sifreSifirla(EPOSTA, kod, YENI_SIFRE, YENI_SIFRE + "x").contains("eşleşmiyor"));
        kontrol("sifirlama: olmayan hesap HATA_KURTARMA",
                KullaniciYoneticisi.HATA_KURTARMA.equals(y.sifreSifirla("yok@x.com", kod, YENI_SIFRE, YENI_SIFRE)));
        kontrol("sifirlama: yanlis kod HATA_KURTARMA",
                KullaniciYoneticisi.HATA_KURTARMA.equals(y.sifreSifirla(EPOSTA, "AAAA-AAAA-AAAA-AAAA", YENI_SIFRE, YENI_SIFRE)));
        kontrol("sifirlama: bicimsiz kod HATA_KURTARMA",
                KullaniciYoneticisi.HATA_KURTARMA.equals(y.sifreSifirla(EPOSTA, "", YENI_SIFRE, YENI_SIFRE)));
        // adi iceren sifre: kod dogrulanmadan ad kurali uygulanmaz, yoksa mesaj hesap varligini ve adi sizdirirdi
        kontrol("sifirlama: yanlis kodla adi iceren sifre yine HATA_KURTARMA",
                KullaniciYoneticisi.HATA_KURTARMA.equals(y.sifreSifirla(EPOSTA, "AAAA-AAAA-AAAA-AAAA", "Yilmaz2027x", "Yilmaz2027x")));
        kontrol("sifirlama: dogru kodla adi iceren sifre ad kurali mesaji",
                y.sifreSifirla(EPOSTA, kod, "Yilmaz2027x", "Yilmaz2027x").contains("adınızı"));
        kontrol("sifirlama: basarisizlikta kod verilmez", y.sonKurtarmaKodu() == null);
        kontrol("sifirlama: eski sifre hala gecerli", EPOSTA.equals(y.girisYap(EPOSTA, SIFRE)));

        // basarili sifirlama: kucuk harf, bosluklu, tiresiz kod kabul
        String girilen = " " + tiresiz.toLowerCase().substring(0, 8) + " " + tiresiz.toLowerCase().substring(8) + " ";
        kontrol("sifirlama: kucuk harf/bosluklu/tiresiz kodla basarili",
                y.sifreSifirla(" AYSE.Yilmaz@airbridge.com ", girilen, YENI_SIFRE, YENI_SIFRE) == null);
        String yeniKod = y.sonKurtarmaKodu();
        kontrol("sifirlama: yeni kod verilir, eskisinden farkli", yeniKod != null && yeniKod.matches(KOD_BICIMI) && !yeniKod.equals(kod));
        kontrol("sifirlama sonrasi eski sifre reddedilir", y.girisYap(EPOSTA, SIFRE) == null);
        kontrol("sifirlama sonrasi yeni sifre calisir", EPOSTA.equals(yeni(d).girisYap(EPOSTA, YENI_SIFRE)));
        kontrol("sifirlama sonrasi eski kod reddedilir",
                KullaniciYoneticisi.HATA_KURTARMA.equals(y.sifreSifirla(EPOSTA, kod, SIFRE, SIFRE)));
        String sonra = Files.readString(d, StandardCharsets.UTF_8);
        kontrol("sifirlama sonrasi dosyada duz sifre/kod yok", !sonra.contains(YENI_SIFRE) && !sonra.contains(yeniKod)
                && !sonra.contains(yeniKod.replace("-", "")) && sonra.strip().split(";", -1).length == 8);
        kontrol("sifirlama sonrasi yeni kod calisir", y.sifreSifirla(EPOSTA, yeniKod, SIFRE, SIFRE) == null);
        kod = y.sonKurtarmaKodu();

        // yanlis kod denemeleri e-posta kilidine sayilir (giris hatalariyla birlikte)
        KullaniciYoneticisi.kilitleriSifirla();
        y.girisYap(EPOSTA, "Yanlis2026!");
        y.girisYap(EPOSTA, "Yanlis2026!");
        for (int i = 0; i < 2; i++) {
            y.sifreSifirla(EPOSTA, "AAAA-AAAA-AAAA-AAAA", YENI_SIFRE, YENI_SIFRE);
        }
        kontrol("2 giris + 2 kod hatasinda kilit yok", y.kilitKalanSaniye(EPOSTA) == 0);
        String besinci = y.sifreSifirla(EPOSTA, "AAAA-AAAA-AAAA-AAAA", YENI_SIFRE, YENI_SIFRE);
        kontrol("5. yanlis denemede kilit: " + besinci, y.kilitKalanSaniye(EPOSTA) == 30 && besinci.contains("sn sonra"));
        kontrol("kilitliyken dogru kod da reddedilir",
                y.sifreSifirla(EPOSTA, kod, YENI_SIFRE, YENI_SIFRE).contains("sn sonra") && y.sonKurtarmaKodu() == null);
        kontrol("kilitliyken giris de reddedilir", y.girisYap(EPOSTA, SIFRE) == null && y.sonHata().contains("sn sonra"));
        KullaniciYoneticisi.kilitleriSifirla();
        for (int i = 0; i < 5; i++) {
            y.sifreSifirla("yok@x.com", "AAAA-AAAA-AAAA-AAAA", YENI_SIFRE, YENI_SIFRE);
        }
        kontrol("olmayan hesap da 5 yanlis kodda kilitlenir (varlik sizmaz)", y.kilitKalanSaniye("yok@x.com") == 30);
        y.girisYap(EPOSTA, "Yanlis2026!");
        kontrol("kilitsiz hesapta basarili sifirlama kilit kaydini siler",
                y.sifreSifirla(EPOSTA, kod, YENI_SIFRE, YENI_SIFRE) == null);
        kod = y.sonKurtarmaKodu();
        for (int i = 0; i < 4; i++) {
            y.girisYap(EPOSTA, "Yanlis2026!");
        }
        kontrol("silinen kayit sonrasi 4 hata yine kilitlemez", y.kilitKalanSaniye(EPOSTA) == 0);
        KullaniciYoneticisi.kilitleriSifirla();

        // 6 alanli eski satir: okunur, giris calisir, sifirlama HATA_KURTARMA; baska kayitta 6 alanli kalir
        Path eski = klasor.resolve("h7-eski.abg");
        String eskiSatir = eskiBicim(Files.readString(d, StandardCharsets.UTF_8).strip());
        String yediAlan = eskiSatir.replace(EPOSTA, "yedi@x.com") + ";" + "0".repeat(32);
        String bozukHex = eskiSatir.replace(EPOSTA, "hex@x.com") + ";" + "zz".repeat(16) + ";" + "0".repeat(64);
        String kisaHash = eskiSatir.replace(EPOSTA, "kisa@x.com") + ";" + "0".repeat(32) + ";" + "0".repeat(54);
        Files.writeString(eski, eskiSatir + "\n" + yediAlan + "\n" + bozukHex + "\n" + kisaHash + "\n", StandardCharsets.UTF_8);
        KullaniciYoneticisi ye = yeni(eski);
        kontrol("6 alanli eski satir yuklenir; 7 alan/bozuk hex/kisa hash bozuk sayilir", ye.hesapSayisi() == 1);
        kontrol("6 alanli eski hesapla giris", EPOSTA.equals(ye.girisYap(EPOSTA, YENI_SIFRE)));
        kontrol("kurtarma kodu olmayan hesapta sifirlama HATA_KURTARMA",
                KullaniciYoneticisi.HATA_KURTARMA.equals(ye.sifreSifirla(EPOSTA, kod, SIFRE, SIFRE)));
        kontrol("eski hesapta yeni kayit", ye.hesapOlustur("Mehmet Kaya", "mehmet@x.com", SIFRE, SIFRE) == null);
        ye.sonKurtarmaKodu();
        String eskiSonra = Files.readString(eski, StandardCharsets.UTF_8);
        kontrol("eski satir 6 alanli aynen kaldi, bozuk satirlar korundu", eskiSonra.contains(eskiSatir + "\n")
                && eskiSonra.contains(yediAlan + "\n") && eskiSonra.contains(bozukHex + "\n") && eskiSonra.contains(kisaHash + "\n"));

        // adSoyadGetir
        kontrol("adSoyadGetir: kayitli e-posta", AD.equals(y.adSoyadGetir(EPOSTA)));
        kontrol("adSoyadGetir: buyuk harfli/bosluklu e-posta", AD.equals(y.adSoyadGetir("  AYSE.yilmaz@AirBridge.com ")));
        kontrol("adSoyadGetir: olmayan/bos/null e-posta null",
                y.adSoyadGetir("yok@x.com") == null && y.adSoyadGetir("") == null && y.adSoyadGetir(null) == null);
        kontrol("adSoyadGetir: baska pencerenin actigi hesap", "Mehmet Kaya".equals(yeni(eski).adSoyadGetir("mehmet@x.com")));

        // yazma basarisizsa kod verilmez ve eski kod gecerli kalir
        Path kilitliKlasor = Files.createDirectory(klasor.resolve("salt-okunur"));
        Path kd = kilitliKlasor.resolve("h9.abg");
        KullaniciYoneticisi yk = yeni(kd);
        yk.hesapOlustur(AD, EPOSTA, SIFRE, SIFRE);
        String kkod = yk.sonKurtarmaKodu();
        boolean saltOkunur = kilitliKlasor.toFile().setWritable(false);
        String yazilamadi = yk.sifreSifirla(EPOSTA, kkod, YENI_SIFRE, YENI_SIFRE);
        kilitliKlasor.toFile().setWritable(true);
        kontrol("yazilamayan dosyada sifirlama hata doner, kod verilmez",
                saltOkunur && yazilamadi != null && yk.sonKurtarmaKodu() == null);
        kontrol("yazilamayinca eski sifre ve eski kod gecerli", EPOSTA.equals(yk.girisYap(EPOSTA, SIFRE))
                && yk.sifreSifirla(EPOSTA, kkod, YENI_SIFRE, YENI_SIFRE) == null);

        // okunamayan dosya: yeni islemler de yazmaz
        Path okunamaz = klasor.resolve("bozuk-utf8-2.abg");
        byte[] ham = {'H', 'E', 'S', 'A', 'P', ';', (byte) 0xC3, (byte) 0x28, (byte) 0xFF, '\n'};
        Files.write(okunamaz, ham);
        KullaniciYoneticisi yo = yeni(okunamaz);
        kontrol("okunamayan dosyada sifirlama ve degistirme HATA_DOSYA",
                KullaniciYoneticisi.HATA_DOSYA.equals(yo.sifreSifirla(EPOSTA, kod, YENI_SIFRE, YENI_SIFRE))
                        && KullaniciYoneticisi.HATA_DOSYA.equals(yo.sifreDegistir(EPOSTA, SIFRE, YENI_SIFRE, YENI_SIFRE)));
        kontrol("okunamayan dosya degismedi (yeni islemler)", ayniBaytlar(ham, Files.readAllBytes(okunamaz)));
    }

    static void sifreDegistirTestleri(Path klasor) throws IOException {
        Path d = klasor.resolve("h8.abg");
        Files.writeString(d, "cop satir\nHESAP;x@y.com;Ali Veli;abc;00;00\n", StandardCharsets.UTF_8);
        KullaniciYoneticisi y = yeni(d);
        y.hesapOlustur(AD, EPOSTA, SIFRE, SIFRE);
        String kod = y.sonKurtarmaKodu();

        kontrol("degistir: bos mevcut sifre", y.sifreDegistir(EPOSTA, "", YENI_SIFRE, YENI_SIFRE).contains("boş"));
        kontrol("degistir: mevcut sifre yanlis",
                "Mevcut şifre hatalı.".equals(y.sifreDegistir(EPOSTA, "Yanlis2026!", YENI_SIFRE, YENI_SIFRE)));
        kontrol("degistir: yeni = eski", "Yeni şifre eskisiyle aynı olamaz.".equals(y.sifreDegistir(EPOSTA, SIFRE, SIFRE, SIFRE)));
        kontrol("degistir: yeni sifre kisa", y.sifreDegistir(EPOSTA, SIFRE, "Kisa1", "Kisa1").contains("en az 8"));
        kontrol("degistir: yeni sifre adi iceriyor", y.sifreDegistir(EPOSTA, SIFRE, "Yilmaz2027x", "Yilmaz2027x").contains("adınızı"));
        kontrol("degistir: yeni sifre yaygin", y.sifreDegistir(EPOSTA, SIFRE, "Password1", "Password1").contains("yaygın"));
        kontrol("degistir: tekrar eslesmez", y.sifreDegistir(EPOSTA, SIFRE, YENI_SIFRE, YENI_SIFRE + "x").contains("eşleşmiyor"));
        kontrol("degistir: kural hatalari kilide sayilmaz (1 yanlis sifre var)", y.kilitKalanSaniye(EPOSTA) == 0);
        for (int i = 0; i < 3; i++) {
            y.sifreDegistir(EPOSTA, "Yanlis2026!", YENI_SIFRE, YENI_SIFRE);
        }
        kontrol("degistir: 4 yanlis mevcut sifrede kilit yok", y.kilitKalanSaniye(EPOSTA) == 0);
        String besinci = y.sifreDegistir(EPOSTA, "Yanlis2026!", YENI_SIFRE, YENI_SIFRE);
        kontrol("degistir: 5. yanlis mevcut sifrede kilit: " + besinci, y.kilitKalanSaniye(EPOSTA) == 30 && besinci.contains("sn sonra"));
        kontrol("degistir: kilitliyken dogru sifre de reddedilir",
                y.sifreDegistir(EPOSTA, SIFRE, YENI_SIFRE, YENI_SIFRE).contains("sn sonra"));
        ZAMAN[0] += 30_000;
        kontrol("degistir: kilit bitince basarili", y.sifreDegistir(EPOSTA, SIFRE, YENI_SIFRE, YENI_SIFRE) == null);
        kontrol("degistir: kurtarma kodu uretilmez", y.sonKurtarmaKodu() == null);
        kontrol("degistir: eski sifre reddedilir", y.girisYap(EPOSTA, SIFRE) == null);
        kontrol("degistir: yeni sifre calisir (yeniden yukleyince de)", EPOSTA.equals(yeni(d).girisYap(EPOSTA, YENI_SIFRE)));
        String icerik = Files.readString(d, StandardCharsets.UTF_8);
        kontrol("degistir: dosyada duz sifre/kod yok, bozuk satirlar duruyor", !icerik.contains(YENI_SIFRE) && !icerik.contains(SIFRE)
                && !icerik.contains(kod.replace("-", "")) && icerik.contains("cop satir\n")
                && icerik.contains("HESAP;x@y.com;Ali Veli;abc;00;00\n"));
        kontrol("degistir: olmayan hesap mevcut sifre hatali",
                "Mevcut şifre hatalı.".equals(y.sifreDegistir("yok@x.com", SIFRE, YENI_SIFRE + "a", YENI_SIFRE + "a")));
        // kurtarma kodu sifre degisince ayni kalir
        kontrol("degistir: kurtarma kodu degismedi, eski kodla sifirlama calisir", y.sifreSifirla(EPOSTA, kod, SIFRE, SIFRE) == null
                && EPOSTA.equals(y.girisYap(EPOSTA, SIFRE)));
        y.sonKurtarmaKodu();
        String son = Files.readString(d, StandardCharsets.UTF_8);
        kontrol("sifirlama + degistirme sonrasi bozuk satirlar hala dosyada",
                son.contains("cop satir\n") && son.contains("HESAP;x@y.com;Ali Veli;abc;00;00\n"));
    }

    static void oturumTestleri() {
        String[][] tablo = {{"Ayşe Yılmaz", "AY"}, {"ışıl arı", "IA"}, {"irem", "İR"}, {"", "?"}, {"   ", "?"},
                {"Mehmet Ali Kaya", "MK"}, {"A", "A"}, {"çağrı öztürk", "ÇÖ"}};
        for (String[] t : tablo) {
            String b = new Oturum("x@y.com", t[0]).basHarfler();
            kontrol("basHarfler [" + t[0] + "] -> " + b, t[1].equals(b));
        }
        kontrol("basHarfler null ad -> ?", "?".equals(new Oturum("x@y.com", null).basHarfler()));
        Oturum o = new Oturum(EPOSTA, AD);
        kontrol("Oturum e-posta ve ad tasir", EPOSTA.equals(o.eposta) && AD.equals(o.adSoyad));
    }

    static void klasoruSil(Path klasor) throws IOException {
        try (Stream<Path> yollar = Files.walk(klasor)) {
            yollar.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
        }
    }
}
