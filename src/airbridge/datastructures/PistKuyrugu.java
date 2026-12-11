package airbridge.datastructures;

import airbridge.DosyaYoneticisi;
import airbridge.model.FlightStatus;
import airbridge.model.KuyrukNode;
import airbridge.model.UcusNode;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

// Kalkis ve inis izni bekleyen ucuslari tutan kuyruk (ilk giren ilk cikar)
public class PistKuyrugu {
    public static final String KUYRUK_DOSYASI = "kuyruk.abg";
    public static final String KALKIS = "KALKIS";
    public static final String INIS = "INIS";

    private KuyrukNode bas;  // siradaki ilk ucus (front)
    private KuyrukNode son;  // siranin sonundaki ucus (rear)
    private int ucakSayisi;  // listeyi gezmeden sayiyi verebilmek icin tutulur

    private String dosyaYolu; // null ise kuyruk yalniz bellekte kalir
    // okunamayan satirlar silinmesin diye ham halleriyle tutulur, her kayitta sona yazilir
    private DinamikDizi<String> korunanSatirlar = new DinamikDizi<>();
    // son yuklemede okunamayan dosyanin adi, sorun yoksa null (uyari mesaji icin)
    private String okunamayanDosya;

    public PistKuyrugu() {
        bas = null;
        son = null;
    }

    // "Kalkis", "Inis", "inis" ve Turkce noktali yazimlari yazilari KALKIS / INIS sabitine cevirir, taninmazsa null.
    // toLowerCase kullanilmaz: Turkce ve Ingilizce yerelde I/i harfi farkli davranir.
    public static String islemTipiNormalle(String islemTipi) {
        if (islemTipi == null || islemTipi.trim().isEmpty()) {
            return null;
        }

        char ilkHarf = islemTipi.trim().charAt(0);
        if (ilkHarf == 'K' || ilkHarf == 'k') {
            return KALKIS;
        }
        // u0130 = buyuk noktali I, u0131 = kucuk noktasiz i
        if (ilkHarf == 'I' || ilkHarf == 'i' || ilkHarf == '\u0130' || ilkHarf == '\u0131') {
            return INIS;
        }
        return null;
    }

    // kod dosyada alan ayiricisi (;) veya satir sonu icermemeli, "YOK" ise pistte bos pist demektir
    private static boolean kodGecerliMi(String ucusKodu) {
        return ucusKodu != null && !ucusKodu.isEmpty() && !ucusKodu.contains(";")
                && !ucusKodu.contains("\n") && !ucusKodu.contains("\r")
                && !ucusKodu.equalsIgnoreCase("YOK");
    }

    // ucagi siranin sonuna ekler, kod/tip gecersizse veya kod zaten kuyruktaysa false
    public boolean sirayaEkle(String ucusKodu, String islemTipi) {
        String kod = ucusKodu == null ? null : ucusKodu.trim();
        String tip = islemTipiNormalle(islemTipi);
        if (!kodGecerliMi(kod) || tip == null || kuyruktaMi(kod)) {
            return false;
        }

        sonaEkle(kod, tip);
        kaydet();
        return true;
    }

    // kontrolsuz ekleme: kontrolu ve kaydi cagiran yapar (dosyadan yuklemede de kullanilir)
    private void sonaEkle(String ucusKodu, String islemTipi) {
        KuyrukNode yeniUcus = new KuyrukNode(ucusKodu, islemTipi);
        ucakSayisi++;

        // kuyruk bossa ilk ucak hem bas hem son olur
        if (bas == null) {
            bas = yeniUcus;
            son = yeniUcus;
            return;
        }

        son.next = yeniUcus;
        son = yeniUcus;
    }

    // kuyrugu dosyadan okur, sonraki her degisiklik ayni dosyaya kaydedilir
    public void dosyadanYukle(String dosyaYolu) {
        Path dosya = Path.of(dosyaYolu);
        bas = null;
        son = null;
        ucakSayisi = 0;
        korunanSatirlar = new DinamikDizi<>();
        okunamayanDosya = null;

        if (Files.exists(dosya)) {
            try {
                satirlariIsle(Files.readString(dosya));
            } catch (IOException e) {
                System.out.println("Kuyruk dosyasi okuma hatasi: " + e.getMessage());
                okunamayanDosya = String.valueOf(dosya.getFileName());
                this.dosyaYolu = null; // onceki yuklemeden kalan yol da kapatilir
                // okunamayan dosyaya kayit acilirsa ilk degisiklikte icindeki veri ezilir
                return;
            }
        }

        // kayit en sonda acilir ki okurken her satirda dosya bastan yazilmasin
        this.dosyaYolu = dosyaYolu;
        if (!Files.exists(dosya)) {
            kaydet(); // ilk calistirmada dosyayi olustur
        }
    }

    // her satir "ucusKodu;KALKIS|INIS" bicimindedir, bozuk veya tekrar eden satir ham haliyle saklanir
    private void satirlariIsle(String icerik) {
        if (icerik.startsWith("\uFEFF")) {
            icerik = icerik.substring(1); // BOM soyulur
        }

        for (String satir : icerik.split("\\R")) {
            if (satir.trim().isEmpty()) {
                continue;
            }

            String[] parca = satir.trim().split(";", -1);
            String kod = parca.length == 2 ? parca[0].trim() : null;
            String tip = parca.length == 2 ? islemTipiNormalle(parca[1]) : null;

            if (kodGecerliMi(kod) && tip != null && !kuyruktaMi(kod)) {
                sonaEkle(kod, tip);
            } else {
                korunanSatirlar.ekle(satir);
            }
        }
    }

    // kuyrugu siraliyla, ardindan korunan bozuk satirlari dosyaya bastan yazar
    private void kaydet() {
        if (dosyaYolu == null) {
            return;
        }

        StringBuilder icerik = new StringBuilder();
        KuyrukNode gecici = bas;
        while (gecici != null) {
            icerik.append(gecici.ucusKodu).append(";").append(gecici.islemTipi).append("\n");
            gecici = gecici.next;
        }
        for (int i = 0; i < korunanSatirlar.boyut(); i++) {
            icerik.append(korunanSatirlar.getir(i)).append("\n");
        }

        DosyaYoneticisi.dosyayiYenidenYaz(dosyaYolu, icerik.toString());
    }

    // siranin basindaki ucagi cikarip dondurur, kuyruk bossa null
    public KuyrukNode siradanCikar() {
        if (bas == null) {
            return null;
        }

        KuyrukNode cikan = bas;
        bas = bas.next;

        // son ucak da cikinca kuyruk tamamen bosalir, son'u da sifirla
        if (bas == null) {
            son = null;
        }

        cikan.next = null;
        ucakSayisi--;
        kaydet();
        return cikan;
    }

    // bekleyen tum ucuslari siralariyla ekrana yazdirir
    public void sirayiGoster() {
        if (bas == null) {
            System.out.println("Pist kuyrugunda bekleyen ucus yok.");
            return;
        }

        KuyrukNode gecici = bas;
        int sira = 1;
        while (gecici != null) {
            System.out.println(sira + ") " + gecici.ucusKodu + " | Islem: " + gecici.islemTipi);
            gecici = gecici.next;
            sira++;
        }
    }

    // siradaki ilk ucagi kuyruktan cikarmadan dondurur (peek), kuyruk bossa null
    public KuyrukNode siradakiUcus() {
        return bas;
    }

    public int ucakSayisi() {
        return ucakSayisi;
    }

    // null = dosya sorunsuz; arayuz acilista bu uyariyi gosterir
    public String dosyaHatasi() {
        if (okunamayanDosya == null) {
            return null;
        }
        return okunamayanDosya + " okunamadi (UTF-8 degil ya da erisilemiyor). Dosya korunuyor, degisiklik kaydedilmez.";
    }

    public boolean bosMu() {
        return bas == null;
    }

    // silinen ucus kuyrukta kalmasin diye kodu verilen ucagi siranin neresinde olursa olsun cikarir
    public boolean kuyrukttanCikar(String ucusKodu) {
        if (!bellektenCikar(ucusKodu)) {
            return false;
        }
        kaydet();
        return true;
    }

    // kuyruktan cikarir ama kaydetmez, toplu temizlikte dosya bir kez yazilsin diye ayrildi
    private boolean bellektenCikar(String ucusKodu) {
        KuyrukNode onceki = null;
        KuyrukNode gecici = bas;
        while (gecici != null) {
            if (ucusKodu != null && ucusKodu.equals(gecici.ucusKodu)) {
                if (onceki == null) {
                    bas = gecici.next;
                } else {
                    onceki.next = gecici.next;
                }
                // son dugum cikarsa son isaretcisi bir geriye gelir
                if (gecici == son) {
                    son = onceki;
                }
                ucakSayisi--;
                return true;
            }
            onceki = gecici;
            gecici = gecici.next;
        }
        return false;
    }

    // verilen kodlu ucak kuyrukta bekliyor mu
    public boolean kuyruktaMi(String ucusKodu) {
        if (ucusKodu == null) {
            return false;
        }

        KuyrukNode gecici = bas;
        while (gecici != null) {
            if (gecici.ucusKodu.equals(ucusKodu)) {
                return true;
            }
            gecici = gecici.next;
        }
        return false;
    }

    // tabloda olmayan veya iptal edilmis ucuslari kuyruktan cikarir, cikarilan sayisini doner
    public int gecersizleriCikar(UcusHashTable ucuslar) {
        if (ucuslar == null) {
            return 0;
        }

        // gezerken silmemek icin once gecersiz kodlar toplanir
        DinamikDizi<String> gecersizler = new DinamikDizi<>();
        KuyrukNode gecici = bas;
        while (gecici != null) {
            UcusNode ucus = ucuslar.ara(gecici.ucusKodu);
            if (ucus == null || ucus.durum == FlightStatus.IPTAL) {
                gecersizler.ekle(gecici.ucusKodu);
            }
            gecici = gecici.next;
        }

        for (int i = 0; i < gecersizler.boyut(); i++) {
            bellektenCikar(gecersizler.getir(i));
        }
        if (gecersizler.boyut() > 0) {
            kaydet();
        }
        return gecersizler.boyut();
    }
}
