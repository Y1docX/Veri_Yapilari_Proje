package airbridge;

import airbridge.datastructures.PistKuyrugu;
import airbridge.datastructures.UcusHashTable;
import airbridge.model.FlightStatus;
import airbridge.model.KuyrukNode;
import airbridge.model.UcusNode;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

// Pist kuyrugunu elle kontrol eden basit test (kutuphane kullanmadan)
// Calistirma: javac -d out -sourcepath src test/airbridge/PistKuyruguTest.java && java -cp out airbridge.PistKuyruguTest
public class PistKuyruguTest {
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

    public static void main(String[] args) throws IOException {
        PistKuyrugu kuyruk = new PistKuyrugu();

        kontrol("bos kuyruk bosMu true olmali", kuyruk.bosMu());
        kontrol("bos kuyrukta ucak sayisi 0 olmali", kuyruk.ucakSayisi() == 0);
        kontrol("bos kuyruktan cikarinca null donmeli", kuyruk.siradanCikar() == null);
        kontrol("bos kuyrukta siradakiUcus null olmali", kuyruk.siradakiUcus() == null);
        kontrol("bos kuyrukta kuyruktaMi false olmali", !kuyruk.kuyruktaMi("TK1"));

        kuyruk.sirayaEkle("TK1", "KALKIS");
        kuyruk.sirayaEkle("TK2", "INIS");
        kuyruk.sirayaEkle("TK3", "KALKIS");

        kontrol("ekleyince bosMu false olmali", !kuyruk.bosMu());
        kontrol("3 ekleyince sayac 3 olmali", kuyruk.ucakSayisi() == 3);
        kontrol("siradakiUcus ilk eklenen olmali", kuyruk.siradakiUcus().ucusKodu.equals("TK1"));
        kontrol("siradakiUcus cikarmamali", kuyruk.ucakSayisi() == 3 && kuyruk.siradakiUcus().ucusKodu.equals("TK1"));

        kontrol("kuyruktaki ucak bulunmali", kuyruk.kuyruktaMi("TK2"));
        kontrol("kuyrukta olmayan ucak bulunmamali", !kuyruk.kuyruktaMi("XX9"));

        KuyrukNode ilk = kuyruk.siradanCikar();
        kontrol("ilk giren ilk cikmali", ilk.ucusKodu.equals("TK1") && ilk.islemTipi.equals("KALKIS"));
        kontrol("cikarinca sayac azalmali", kuyruk.ucakSayisi() == 2);
        kontrol("cikan ucak artik kuyrukta olmamali", !kuyruk.kuyruktaMi("TK1"));

        kontrol("ikinci sirada TK2 cikmali", kuyruk.siradanCikar().ucusKodu.equals("TK2"));
        kontrol("ucuncu sirada TK3 cikmali", kuyruk.siradanCikar().ucusKodu.equals("TK3"));
        kontrol("tamamen bosalinca bosMu true olmali", kuyruk.bosMu());
        kontrol("tamamen bosalinca sayac 0 olmali", kuyruk.ucakSayisi() == 0);
        kontrol("bosalinca fazladan cikarma sayaci bozmamali", kuyruk.siradanCikar() == null && kuyruk.ucakSayisi() == 0);

        // son = null hatasini yakalar: bosalan kuyruga tekrar ekleme
        kuyruk.sirayaEkle("TK4", "INIS");
        kuyruk.sirayaEkle("TK5", "KALKIS");
        kontrol("bosalan kuyruga tekrar eklenince sayac 2 olmali", kuyruk.ucakSayisi() == 2);
        kontrol("tekrar eklemede ilk ucak TK4 olmali", kuyruk.siradanCikar().ucusKodu.equals("TK4"));
        kontrol("tekrar eklemede ikinci ucak TK5 olmali", kuyruk.siradanCikar().ucusKodu.equals("TK5"));
        kontrol("sonunda kuyruk bos olmali", kuyruk.bosMu() && kuyruk.ucakSayisi() == 0);

        // siranin ortasindan, basindan ve sonundan ucak cikarma
        kuyruk.sirayaEkle("A1", "KALKIS");
        kuyruk.sirayaEkle("A2", "INIS");
        kuyruk.sirayaEkle("A3", "KALKIS");
        kuyruk.sirayaEkle("A4", "INIS");
        kontrol("ortadaki ucak cikarilabilmeli", kuyruk.kuyrukttanCikar("A2") && kuyruk.ucakSayisi() == 3
                && !kuyruk.kuyruktaMi("A2"));
        kontrol("olmayan ucak cikarilamaz", !kuyruk.kuyrukttanCikar("ZZ9") && kuyruk.ucakSayisi() == 3);
        kontrol("null kod cikarilamaz", !kuyruk.kuyrukttanCikar(null) && kuyruk.ucakSayisi() == 3);
        kontrol("bastaki ucak cikarilabilmeli", kuyruk.kuyrukttanCikar("A1")
                && kuyruk.siradakiUcus().ucusKodu.equals("A3"));
        kontrol("sondaki ucak cikarilabilmeli", kuyruk.kuyrukttanCikar("A4") && kuyruk.ucakSayisi() == 1);
        kuyruk.sirayaEkle("A5", "INIS");
        kontrol("sondan cikarinca son dogru kalmali, yeni ucak sona eklenmeli",
                kuyruk.siradanCikar().ucusKodu.equals("A3") && kuyruk.siradanCikar().ucusKodu.equals("A5")
                && kuyruk.bosMu());
        kuyruk.sirayaEkle("A6", "KALKIS");
        kontrol("tek ucak cikarilinca kuyruk bosalmali ve tekrar kullanilabilmeli",
                kuyruk.kuyrukttanCikar("A6") && kuyruk.bosMu() && kuyruk.ucakSayisi() == 0);
        kuyruk.sirayaEkle("A7", "INIS");
        kontrol("bosalan kuyruga tekrar ekleme calismali", kuyruk.siradakiUcus().ucusKodu.equals("A7"));

        girisKurallariTesti();
        islemTipiTablosuTesti();
        kaliciliktaTesti();
        gecersizleriCikarTesti();

        System.out.println("\nToplam: " + toplam + ", gecen: " + gecen + ", kalan: " + hataSayisi);
        if (hataSayisi > 0) {
            System.exit(1);
        }
    }

    // gecersiz kod ve tekrar eden kod siraya girmemeli, sayac degismemeli
    static void girisKurallariTesti() {
        PistKuyrugu kuyruk = new PistKuyrugu();
        kontrol("gecerli ucak eklenince true donmeli", kuyruk.sirayaEkle("TK1", "KALKIS"));
        kontrol("null kod eklenmemeli", !kuyruk.sirayaEkle(null, "KALKIS") && kuyruk.ucakSayisi() == 1);
        kontrol("bos kod eklenmemeli", !kuyruk.sirayaEkle("", "KALKIS") && !kuyruk.sirayaEkle("   ", "KALKIS")
                && kuyruk.ucakSayisi() == 1);
        kontrol("; iceren kod eklenmemeli", !kuyruk.sirayaEkle("TK;1", "KALKIS") && kuyruk.ucakSayisi() == 1);
        kontrol("satir sonu iceren kod eklenmemeli", !kuyruk.sirayaEkle("TK\n2", "INIS")
                && !kuyruk.sirayaEkle("TK\r2", "INIS") && kuyruk.ucakSayisi() == 1);
        kontrol("taninmayan islem tipi eklenmemeli", !kuyruk.sirayaEkle("TK2", "UCUS")
                && !kuyruk.sirayaEkle("TK2", null) && !kuyruk.sirayaEkle("TK2", "") && kuyruk.ucakSayisi() == 1);
        kontrol("ayni kod ikinci kez eklenmemeli", !kuyruk.sirayaEkle("TK1", "INIS") && kuyruk.ucakSayisi() == 1);
        kontrol("kirpilmis kod da tekrar sayilmali", !kuyruk.sirayaEkle("  TK1 ", "INIS") && kuyruk.ucakSayisi() == 1);
        kuyruk.sirayaEkle("  TK3 ", "kalkis");
        kontrol("kod kirpilip tip sabit olarak saklanmali", kuyruk.siradakiUcus().next.ucusKodu.equals("TK3")
                && kuyruk.siradakiUcus().next.islemTipi.equals(PistKuyrugu.KALKIS));
        kuyruk.sirayaEkle("TK4", "\u0130ni\u015f");
        kontrol("Turkce tip sabite cevrilmeli", kuyruk.kuyrukttanCikar("TK1") && kuyruk.kuyrukttanCikar("TK3")
                && kuyruk.siradakiUcus().islemTipi.equals(PistKuyrugu.INIS));
        kontrol("kuyruktaMi(null) false olmali", !kuyruk.kuyruktaMi(null));
        // "YOK" pistte bos pist anlamina geldigi icin pist alamaz ve kuyrugun basinda takili kalirdi
        int onceki = kuyruk.ucakSayisi();
        kontrol("YOK kodlu ucak kuyruga eklenmemeli (buyuk/kucuk harf farksiz)",
                !kuyruk.sirayaEkle("YOK", "KALKIS") && !kuyruk.sirayaEkle(" yok ", "INIS")
                && kuyruk.ucakSayisi() == onceki);
        kontrol("sabitler dogru olmali", PistKuyrugu.KALKIS.equals("KALKIS") && PistKuyrugu.INIS.equals("INIS")
                && PistKuyrugu.KUYRUK_DOSYASI.equals("kuyruk.abg"));
    }

    // islemTipiNormalle tablosu hem Locale.ROOT hem tr-TR varsayilan yerelde ayni sonucu vermeli
    static void islemTipiTablosuTesti() {
        Locale eski = Locale.getDefault();
        try {
            Locale[] yereller = {Locale.ROOT, Locale.forLanguageTag("tr-TR")};
            for (Locale yerel : yereller) {
                Locale.setDefault(yerel);
                String ek = " (" + yerel.toLanguageTag() + ")";
                kontrol("Kalkis tablosu" + ek, "KALKIS".equals(PistKuyrugu.islemTipiNormalle("KALKIS"))
                        && "KALKIS".equals(PistKuyrugu.islemTipiNormalle("Kalkis"))
                        && "KALKIS".equals(PistKuyrugu.islemTipiNormalle("kalkis"))
                        && "KALKIS".equals(PistKuyrugu.islemTipiNormalle("Kalk\u0131\u015f"))
                        && "KALKIS".equals(PistKuyrugu.islemTipiNormalle("  K  ")));
                kontrol("Inis tablosu" + ek, "INIS".equals(PistKuyrugu.islemTipiNormalle("INIS"))
                        && "INIS".equals(PistKuyrugu.islemTipiNormalle("Inis"))
                        && "INIS".equals(PistKuyrugu.islemTipiNormalle("inis"))
                        && "INIS".equals(PistKuyrugu.islemTipiNormalle("\u0130ni\u015f"))
                        && "INIS".equals(PistKuyrugu.islemTipiNormalle("\u0131ni\u015f"))
                        && "INIS".equals(PistKuyrugu.islemTipiNormalle(" i ")));
                kontrol("gecersiz tip null donmeli" + ek, PistKuyrugu.islemTipiNormalle(null) == null
                        && PistKuyrugu.islemTipiNormalle("") == null
                        && PistKuyrugu.islemTipiNormalle("   ") == null
                        && PistKuyrugu.islemTipiNormalle("UCUS") == null
                        && PistKuyrugu.islemTipiNormalle("1") == null);
            }
        } finally {
            Locale.setDefault(eski);
        }
    }

    static String oku(Path dosya) throws IOException {
        return Files.readString(dosya, StandardCharsets.UTF_8);
    }

    static void yaz(Path dosya, String icerik) throws IOException {
        Files.write(dosya, icerik.getBytes(StandardCharsets.UTF_8));
    }

    static void klasoruSil(Path klasor) throws IOException {
        try (var akis = Files.list(klasor)) {
            for (Path p : akis.toList()) {
                Files.delete(p);
            }
        }
        Files.delete(klasor);
    }

    // kuyruk.abg kaliciligi: gecici klasorde calisir, cwd'ye dosya yazmaz
    static void kaliciliktaTesti() throws IOException {
        Path klasor = Files.createTempDirectory("airbridge-test");
        try {
            Path dosya = klasor.resolve(PistKuyrugu.KUYRUK_DOSYASI);

            // dosyadanYukle cagrilmadan kuyruk yalniz bellekte kalmali
            PistKuyrugu bellekte = new PistKuyrugu();
            bellekte.sirayaEkle("TK1", "KALKIS");
            bellekte.siradanCikar();
            kontrol("dosyadanYukle cagrilmadan dosya olusmamali",
                    !Files.exists(Path.of(PistKuyrugu.KUYRUK_DOSYASI)) && !Files.exists(dosya));

            // dosya yoksa olusturulur, ekleme sirasi ve tip yeniden yuklemede ayni kalir
            PistKuyrugu kuyruk = new PistKuyrugu();
            kuyruk.dosyadanYukle(dosya.toString());
            kontrol("dosya yoksa olusturulmali", Files.exists(dosya) && oku(dosya).isEmpty());
            kuyruk.sirayaEkle("TK1", "Kalkis");
            kuyruk.sirayaEkle("TK2", "\u0130ni\u015f");
            kuyruk.sirayaEkle("TK3", "KALKIS");
            kontrol("satir bicimi ucusKodu;TIP olmali", oku(dosya).equals("TK1;KALKIS\nTK2;INIS\nTK3;KALKIS\n"));
            kuyruk.sirayaEkle("TK;9", "INIS");
            kuyruk.sirayaEkle("TK1", "INIS");
            kontrol("reddedilen ekleme dosyayi degistirmemeli", oku(dosya).equals("TK1;KALKIS\nTK2;INIS\nTK3;KALKIS\n"));

            PistKuyrugu yeniden = new PistKuyrugu();
            yeniden.dosyadanYukle(dosya.toString());
            kontrol("yeniden yuklemede sira ve tip ayni olmali", yeniden.ucakSayisi() == 3
                    && yeniden.siradakiUcus().ucusKodu.equals("TK1")
                    && yeniden.siradakiUcus().next.ucusKodu.equals("TK2")
                    && yeniden.siradakiUcus().next.islemTipi.equals("INIS")
                    && yeniden.siradakiUcus().next.next.ucusKodu.equals("TK3"));

            // cikarma ve silme kalici olmali
            kontrol("siradanCikar kalici olmali", yeniden.siradanCikar().ucusKodu.equals("TK1")
                    && oku(dosya).equals("TK2;INIS\nTK3;KALKIS\n"));
            yeniden.sirayaEkle("TK4", "INIS");
            kontrol("kuyrukttanCikar kalici olmali", yeniden.kuyrukttanCikar("TK3")
                    && oku(dosya).equals("TK2;INIS\nTK4;INIS\n"));
            String onceki = oku(dosya);
            kontrol("olmayan ucak cikarilinca dosya degismemeli", !yeniden.kuyrukttanCikar("ZZ9")
                    && oku(dosya).equals(onceki));
            PistKuyrugu bosYukle = new PistKuyrugu();
            bosYukle.dosyadanYukle(dosya.toString());
            bosYukle.siradanCikar();
            bosYukle.siradanCikar();
            kontrol("kuyruk bosalinca dosya da bosalmali", oku(dosya).isEmpty() && bosYukle.bosMu());
            kontrol("bos kuyruktan cikarma dosyayi bozmamali", bosYukle.siradanCikar() == null && oku(dosya).isEmpty());

            // bozuk, tekrar eden ve bos kodlu satirlar birebir korunmali
            yaz(dosya, "TK1;KALKIS\nSACMA\n;KALKIS\nTK1;UCUS\n\nTK2;INIS\nTK1;INIS\nTK5;INIS;FAZLA\n");
            PistKuyrugu bozuk = new PistKuyrugu();
            bozuk.dosyadanYukle(dosya.toString());
            kontrol("gecerli satirlar yuklenmeli, bozuklar kuyruga girmemeli", bozuk.ucakSayisi() == 2
                    && bozuk.kuyruktaMi("TK1") && bozuk.kuyruktaMi("TK2") && !bozuk.kuyruktaMi("TK5"));
            kontrol("yuklemek dosyayi degistirmemeli", oku(dosya)
                    .equals("TK1;KALKIS\nSACMA\n;KALKIS\nTK1;UCUS\n\nTK2;INIS\nTK1;INIS\nTK5;INIS;FAZLA\n"));
            bozuk.sirayaEkle("TK3", "KALKIS");
            kontrol("bozuk satirlar degisiklikten sonra dosyada BIREBIR olmali", oku(dosya).equals(
                    "TK1;KALKIS\nTK2;INIS\nTK3;KALKIS\nSACMA\n;KALKIS\nTK1;UCUS\nTK1;INIS\nTK5;INIS;FAZLA\n"));
            bozuk.siradanCikar();
            kontrol("cikarmadan sonra da bozuk satirlar korunmali", oku(dosya).equals(
                    "TK2;INIS\nTK3;KALKIS\nSACMA\n;KALKIS\nTK1;UCUS\nTK1;INIS\nTK5;INIS;FAZLA\n"));

            // BOM soyulmali, kayitta yazilmamali
            yaz(dosya, "\uFEFFTK1;KALKIS\nTK2;INIS\n");
            PistKuyrugu bomlu = new PistKuyrugu();
            bomlu.dosyadanYukle(dosya.toString());
            kontrol("BOM'lu dosyada ilk ucak okunmali", bomlu.ucakSayisi() == 2 && bomlu.kuyruktaMi("TK1"));
            bomlu.sirayaEkle("TK3", "INIS");
            kontrol("kayitta BOM kalmamali", oku(dosya).equals("TK1;KALKIS\nTK2;INIS\nTK3;INIS\n"));

            // CRLF dosya
            yaz(dosya, "TK1;KALKIS\r\nTK2;INIS\r\n");
            PistKuyrugu crlf = new PistKuyrugu();
            crlf.dosyadanYukle(dosya.toString());
            kontrol("CRLF satir sonlari okunmali", crlf.ucakSayisi() == 2 && crlf.kuyruktaMi("TK2"));

            // okunamayan (UTF-8 olmayan) dosyanin baytlari degismemeli
            byte[] bozukBaytlar = {'T', 'K', '1', ';', (byte) 0xDD, '\n'};
            Files.write(dosya, bozukBaytlar);
            PistKuyrugu okunamayan = new PistKuyrugu();
            okunamayan.dosyadanYukle(dosya.toString());
            okunamayan.sirayaEkle("TK2", "INIS");
            okunamayan.siradanCikar();
            kontrol("okunamayan dosyanin baytlari degismemeli", java.util.Arrays.equals(
                    Files.readAllBytes(dosya), bozukBaytlar));

            // Y1: okunamayan dosya arayuze bildirilmeli, mesaj dosya adini soylemeli
            String hata = okunamayan.dosyaHatasi();
            kontrol("okunamayan dosyada dosyaHatasi dolu ve dosya adini soyluyor",
                    hata != null && hata.contains(dosya.getFileName().toString()));
            kontrol("okunabilen dosyada ve dosyasiz kuyrukta dosyaHatasi null",
                    crlf.dosyaHatasi() == null && new PistKuyrugu().dosyaHatasi() == null);
            Files.writeString(dosya, "TK1;KALKIS\n", StandardCharsets.UTF_8);
            okunamayan.dosyadanYukle(dosya.toString());
            kontrol("dosya duzeltilip yeniden yuklenince dosyaHatasi null",
                    okunamayan.dosyaHatasi() == null && okunamayan.kuyruktaMi("TK1"));
        } finally {
            klasoruSil(klasor);
        }
    }

    // tabloda olmayan veya iptal edilmis ucuslar kuyruktan atilmali (tablo bellekte, diske dokunmaz)
    static void gecersizleriCikarTesti() throws IOException {
        UcusHashTable ucuslar = new UcusHashTable();
        ucuslar.ekle(yeniUcus("TK1", FlightStatus.ZAMANINDA));
        ucuslar.ekle(yeniUcus("TK2", FlightStatus.IPTAL));
        ucuslar.ekle(yeniUcus("TK4", FlightStatus.GECIKMELI));

        PistKuyrugu kuyruk = new PistKuyrugu();
        kontrol("null tabloda 0 donmeli", kuyruk.gecersizleriCikar(null) == 0);
        kuyruk.sirayaEkle("TK1", "KALKIS");
        kuyruk.sirayaEkle("TK2", "INIS");
        kuyruk.sirayaEkle("TK3", "KALKIS");
        kuyruk.sirayaEkle("TK4", "INIS");
        kontrol("null tabloda kuyruk degismemeli", kuyruk.gecersizleriCikar(null) == 0 && kuyruk.ucakSayisi() == 4);
        kontrol("iptal ve tabloda olmayan 2 ucus cikarilmali", kuyruk.gecersizleriCikar(ucuslar) == 2);
        kontrol("gecerli ucuslar sirayla kalmali", kuyruk.ucakSayisi() == 2
                && kuyruk.siradakiUcus().ucusKodu.equals("TK1") && kuyruk.siradakiUcus().next.ucusKodu.equals("TK4")
                && !kuyruk.kuyruktaMi("TK2") && !kuyruk.kuyruktaMi("TK3"));
        kontrol("temizlikten sonra sona eklenebilmeli", kuyruk.sirayaEkle("TK2", "INIS")
                && kuyruk.ucakSayisi() == 3);
        kontrol("ikinci temizlik 1 ucus cikarmali (TK2 hala iptal)", kuyruk.gecersizleriCikar(ucuslar) == 1
                && kuyruk.ucakSayisi() == 2);
        kontrol("gecersiz yoksa 0 donmeli", kuyruk.gecersizleriCikar(ucuslar) == 0);

        // hepsi gecersizse kuyruk bosalmali ve tekrar kullanilabilmeli
        PistKuyrugu hepsi = new PistKuyrugu();
        hepsi.sirayaEkle("YOK1", "INIS");
        hepsi.sirayaEkle("YOK2", "KALKIS");
        kontrol("hepsi gecersizse kuyruk bosalmali", hepsi.gecersizleriCikar(ucuslar) == 2 && hepsi.bosMu()
                && hepsi.siradakiUcus() == null);
        kontrol("bosalan kuyruga tekrar ekleme calismali", hepsi.sirayaEkle("TK1", "KALKIS")
                && hepsi.siradakiUcus().ucusKodu.equals("TK1") && hepsi.ucakSayisi() == 1);

        // temizlik kalici olmali
        Path klasor = Files.createTempDirectory("airbridge-test");
        try {
            Path dosya = klasor.resolve(PistKuyrugu.KUYRUK_DOSYASI);
            yaz(dosya, "TK1;KALKIS\nTK2;INIS\nTK3;KALKIS\nSACMA\n");
            PistKuyrugu kalici = new PistKuyrugu();
            kalici.dosyadanYukle(dosya.toString());
            kalici.gecersizleriCikar(ucuslar);
            kontrol("gecersizleriCikar kalici olmali, bozuk satir korunmali",
                    oku(dosya).equals("TK1;KALKIS\nSACMA\n"));
        } finally {
            klasoruSil(klasor);
        }
    }

    static UcusNode yeniUcus(String kod, FlightStatus durum) {
        UcusNode ucus = new UcusNode(kod, "TC-AAA", "THY", "IST", "ESB", "08.12.2026", "09:30", "10:30");
        ucus.durum = durum;
        return ucus;
    }
}
