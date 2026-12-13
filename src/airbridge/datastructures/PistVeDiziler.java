package airbridge.datastructures;

import airbridge.DosyaYoneticisi;
import airbridge.model.KuyrukNode;
import airbridge.model.Pist;
import airbridge.model.PistDurumu;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

// Proje formundaki dinamik diziler (DinamikDizi) ve pist yonetimi
public class PistVeDiziler {
    public static final String TANIM_DOSYASI = "tanimlar.abg";

    // ucus eklerken kullanicinin sececegi veriler, kodda sabit degil dosyadan gelir
    private DinamikDizi<String> havayollari = new DinamikDizi<>();
    private DinamikDizi<String> sehirler = new DinamikDizi<>();
    private DinamikDizi<String> ucakIdleri = new DinamikDizi<>();
    private DinamikDizi<String> saatler = new DinamikDizi<>();

    // havalimanindaki pistleri tutan buyuyen dizi
    private DinamikDizi<Pist> pistler = new DinamikDizi<>();
    private int sonPistNo = 0; // silinen pistin numarasi tekrar verilmesin

    private String dosyaYolu; // null ise degisiklikler sadece bellekte kalir

    // islenemeyen satirlar silinmesin diye ham halleriyle tutulur, her kayitta sona yazilir
    private DinamikDizi<String> korunanSatirlar = new DinamikDizi<>();
    // son yuklemede okunamayan dosyanin adi, sorun yoksa null (uyari mesaji icin)
    private String okunamayanDosya;

    public PistVeDiziler(int pistSayisi) {
        // pistleri Pist-1, Pist-2 ... seklinde olustur
        for (int i = 0; i < pistSayisi; i++) {
            pistEkle();
        }
    }

    // tanimlari ve pistleri dosyadan okur, sonraki her degisiklik ayni dosyaya kaydedilir
    public void dosyadanYukle(String dosyaYolu) {
        Path dosya = Path.of(dosyaYolu);
        okunamayanDosya = null;

        if (Files.exists(dosya)) {
            try {
                satirlariIsle(Files.readString(dosya));
            } catch (IOException e) {
                System.out.println("Tanim dosyasi okuma hatasi: " + e.getMessage());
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

    // her satir "TUR;deger" bicimindedir, islenemeyen satirlar silinmeden korunur
    private void satirlariIsle(String icerik) {
        // dosya okunduysa pistler oradan gelir, constructor'in actiklari birakilir
        pistler = new DinamikDizi<>();
        sonPistNo = 0;
        korunanSatirlar = new DinamikDizi<>();

        if (icerik.startsWith("\uFEFF")) {
            icerik = icerik.substring(1); // BOM soyulur
        }

        for (String satir : icerik.split("\\R")) {
            if (satir.trim().isEmpty()) {
                continue;
            }

            // ucus kodu son alan, icinde ; olsa da bolunmesin diye en fazla 4 parca
            String[] parca = satir.trim().split(";", 4);
            if (parca.length < 2) {
                korunanSatirlar.ekle(satir);
                continue;
            }

            switch (parca[0]) {
                case "HAVAYOLU" -> benzersizEkle(havayollari, parca[1]);
                case "SEHIR" -> benzersizEkle(sehirler, parca[1]);
                case "UCAKID" -> benzersizEkle(ucakIdleri, parca[1]);
                case "SAAT" -> benzersizEkle(saatler, parca[1]);
                case "PIST" -> {
                    Pist pist = pistOku(parca);
                    // ayni numara dosyada iki kez varsa ilki gecerli, ikincisi korunur
                    if (pist != null && pistIndeksiBul(pist.pistNo) == -1) {
                        pistler.ekle(pist);
                    } else {
                        korunanSatirlar.ekle(satir);
                    }
                    // yeni pist numarasi dosyadaki en buyuk numaradan devam etsin,
                    // korunan bozuk satirin numarasi da sayilir ki ayni numara yeniden verilmesin
                    int okunanNo = pistNoOku(parca);
                    if (okunanNo > sonPistNo) {
                        sonPistNo = okunanNo;
                    }
                }
                default -> korunanSatirlar.ekle(satir); // bilinmeyen tur silinmez
            }
        }
    }

    // bozuk satirda bile pist numarasi okunabiliyorsa verir, okunamazsa 0
    private int pistNoOku(String[] parca) {
        try {
            return Integer.parseInt(parca[1].trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // "PIST;no;DURUM;ucusKodu" satirini Pist nesnesine cevirir, bozuksa null
    private Pist pistOku(String[] parca) {
        if (parca.length < 4) {
            return null;
        }

        try {
            int pistNo = Integer.parseInt(parca[1].trim());
            Pist pist = new Pist(pistNo, "Pist-" + pistNo);
            // buyuk/kucuk harf farksiz okunur, Locale.ROOT Turkce yerelde i/I sorununu onler
            pist.durum = PistDurumu.valueOf(parca[2].trim().toUpperCase(Locale.ROOT));
            pist.aktifUcusKodu = parca[3];
            return pist;
        } catch (IllegalArgumentException e) {
            return null; // sayi olmayan pist no veya bilinmeyen durum
        }
    }

    // tum tanimlari ve pistleri dosyaya bastan yazar
    private void kaydet() {
        if (dosyaYolu == null) {
            return;
        }

        StringBuilder icerik = new StringBuilder();
        satirlariYaz(icerik, "HAVAYOLU", havayollari);
        satirlariYaz(icerik, "SEHIR", sehirler);
        satirlariYaz(icerik, "UCAKID", ucakIdleri);
        satirlariYaz(icerik, "SAAT", saatler);

        for (int i = 0; i < pistler.boyut(); i++) {
            Pist pist = pistler.getir(i);
            icerik.append("PIST;").append(pist.pistNo).append(";")
                    .append(pist.durum.name()).append(";")
                    .append(pist.aktifUcusKodu).append("\n");
        }
        for (int i = 0; i < korunanSatirlar.boyut(); i++) {
            icerik.append(korunanSatirlar.getir(i)).append("\n");
        }

        DosyaYoneticisi.dosyayiYenidenYaz(dosyaYolu, icerik.toString());
    }

    private void satirlariYaz(StringBuilder icerik, String tur, DinamikDizi<String> dizi) {
        for (int i = 0; i < dizi.boyut(); i++) {
            icerik.append(tur).append(";").append(dizi.getir(i)).append("\n");
        }
    }

    // dinamik diziyi String[] kopyasina cevirir (disariya ic dizi verilmesin)
    private String[] diziyeCevir(DinamikDizi<String> kaynak) {
        String[] kopya = new String[kaynak.boyut()];
        for (int i = 0; i < kopya.length; i++) {
            kopya[i] = kaynak.getir(i);
        }
        return kopya;
    }

    // Main veya UcusBagliListe yeni ucus eklerken sehirleri listelemek icin kullanir
    public String[] getSehirler() {
        return diziyeCevir(sehirler);
    }

    // yeni ucus eklenirken havayollarini listelemek icin dizinin kopyasini dondurur
    public String[] getHavayollari() {
        return diziyeCevir(havayollari);
    }

    // yeni ucus eklenirken ucak ID'lerini listelemek icin dizinin kopyasini dondurur
    public String[] getUcakIdleri() {
        return diziyeCevir(ucakIdleri);
    }

    // numarasi bilinen pistin dizideki yerini bulur, yoksa -1
    private int pistIndeksiBul(int pistNo) {
        for (int i = 0; i < pistler.boyut(); i++) {
            if (pistler.getir(i).pistNo == pistNo) {
                return i;
            }
        }
        return -1;
    }

    // pist yeni numarayla eklenir, numarasi dondurulur
    public int pistEkle() {
        sonPistNo++;
        pistler.ekle(new Pist(sonPistNo, "Pist-" + sonPistNo));
        kaydet();
        return sonPistNo;
    }

    // pist yoksa veya uzerinde ucak varsa silinmez
    public boolean pistSil(int pistNo) {
        int indeks = pistIndeksiBul(pistNo);
        if (indeks == -1) {
            return false;
        }
        if (pistler.getir(indeks).durum == PistDurumu.DOLU) {
            return false;
        }
        pistler.sil(indeks);
        kaydet();
        return true;
    }

    // dosyada islenemedigi icin ham haliyle korunan satir sayisi
    public int bozukSatirSayisi() {
        return korunanSatirlar.boyut();
    }

    // null = dosya sorunsuz; arayuz acilista bu uyariyi gosterir
    public String dosyaHatasi() {
        if (okunamayanDosya == null) {
            return null;
        }
        return okunamayanDosya + " okunamadi (UTF-8 degil ya da erisilemiyor). Dosya korunuyor, degisiklik kaydedilmez.";
    }

    // ucusun yazili oldugu ilk dolu pistin numarasi, hicbir pistte degilse -1
    public int ucusunPistNo(String ucusKodu) {
        if (ucusKodu == null) {
            return -1;
        }
        for (int i = 0; i < pistler.boyut(); i++) {
            Pist pist = pistler.getir(i);
            if (pist.durum == PistDurumu.DOLU && pist.aktifUcusKodu.equals(ucusKodu)) {
                return pist.pistNo;
            }
        }
        return -1;
    }

    public int pistSayisi() {
        return pistler.boyut();
    }

    // arayuzun pistleri tabloda gosterebilmesi icin siradaki pisti verir, sinir disiysa null
    public Pist pistGetir(int indeks) {
        return pistler.getir(indeks);
    }

    public int musaitPistSayisi() {
        int sayac = 0;
        for (int i = 0; i < pistler.boyut(); i++) {
            if (pistler.getir(i).durum == PistDurumu.MUSAIT) {
                sayac++;
            }
        }
        return sayac;
    }

    // tum pistlerin durumunu alt alta ekrana yazdirir
    public void pistleriGoster() {
        System.out.println("\n-- Pist Durumlari --");
        for (int i = 0; i < pistler.boyut(); i++) {
            Pist gecici = pistler.getir(i);
            System.out.println(gecici.pistNo + ") " + gecici.pistKodu
                    + " | Durum: " + gecici.durum.getLabel()
                    + " | Ucus: " + gecici.aktifUcusKodu);
        }
    }

    // pist numarasina gore pisti bulup musait/dolu yapar, doluysa ucus kodunu yazar
    public boolean pistDurumuDegistir(int pistNo, boolean yeniDurum, String ucusKodu) {
        int indeks = pistIndeksiBul(pistNo);
        if (indeks == -1) {
            return false; // boyle bir pist yok
        }

        Pist pist = pistler.getir(indeks);
        if (yeniDurum) {
            pist.durum = PistDurumu.MUSAIT;
            pist.aktifUcusKodu = "YOK"; // pist bossa uzerinde ucus kalmaz
            kaydet();
            return true;
        }

        // bakimdaki pist dolu yapilamaz, sadece musait yapilarak bakimdan cikarilir
        if (pist.durum == PistDurumu.BAKIMDA) {
            return false;
        }
        // dolu pistteki ucagin kodu ezilmesin, once bosaltilmali
        if (pist.durum == PistDurumu.DOLU) {
            return false;
        }
        // kod bos, YOK veya ; / satir sonu iceriyorsa dosya satiri bozulur
        if (ucusKodu == null || ucusKodu.trim().isEmpty() || ucusKodu.trim().equalsIgnoreCase("YOK")
                || ucusKodu.contains(";") || ucusKodu.contains("\n") || ucusKodu.contains("\r")) {
            return false;
        }
        // ayni ucak iki piste yazilmaz; silinince pistlerden biri dolu kalirdi
        if (ucusunPistNo(ucusKodu.trim()) != -1) {
            return false;
        }

        pist.durum = PistDurumu.DOLU;
        pist.aktifUcusKodu = ucusKodu.trim();
        kaydet();
        return true;
    }

    // yeni ucus icin dizideki ilk musait pistin numarasini dondurur, yoksa -1
    public int bosPistBul() {
        for (int i = 0; i < pistler.boyut(); i++) {
            if (pistler.getir(i).durum == PistDurumu.MUSAIT) {
                return pistler.getir(i).pistNo;
            }
        }
        return -1; // bos pist kalmadi
    }

    // ilk bos pisti bulup ucusa atar, pisti dolu yapip ucus kodunu icine yazar
    public int ucusaPistAta(String ucusKodu) {
        int bosPist = bosPistBul();
        if (bosPist == -1) {
            return -1; // atanacak pist yok, ucak beklemeli
        }

        // kod gecersizse atama olmaz, pist numarasi donmez
        if (!pistDurumuDegistir(bosPist, false, ucusKodu)) {
            return -1;
        }
        return bosPist;
    }

    // kuyrugun basindaki ucaga bos pist verir, ikisi de yoksa -1
    public int siradakineIzinVer(PistKuyrugu kuyruk) {
        if (kuyruk == null) {
            return -1;
        }

        KuyrukNode ucak = kuyruk.siradakiUcus();
        if (ucak == null || bosPistBul() == -1) {
            return -1; // pist yoksa ucak kuyruktan cikarilmaz
        }

        // ucak yalniz atama basariliysa kuyruktan cikar, yoksa kaybolurdu
        int pistNo = ucusaPistAta(ucak.ucusKodu);
        if (pistNo != -1) {
            kuyruk.siradanCikar();
        }
        return pistNo;
    }

    // silinen ucus pistte dolu kalmasin diye o ucusa ait pisti musait yapar.
    // Eski dosyada ayni ucus birden fazla piste yazilmis olabilir, hepsi bosaltilir; true = en az biri.
    public boolean ucusPistiniBosalt(String ucusKodu) {
        boolean bosaltildi = false;
        for (int i = 0; i < pistler.boyut(); i++) {
            Pist pist = pistler.getir(i);
            if (pist.durum == PistDurumu.DOLU && pist.aktifUcusKodu.equals(ucusKodu)) {
                pist.durum = PistDurumu.MUSAIT;
                pist.aktifUcusKodu = "YOK";
                bosaltildi = true;
            }
        }
        if (bosaltildi) {
            kaydet(); // dosya bir kez yazilir
        }
        return bosaltildi;
    }

    // pisti bakima alir, uzerindeki ucus varsa kaldirir
    public boolean pistiBakimaAl(int pistNo) {
        int indeks = pistIndeksiBul(pistNo);
        if (indeks == -1) {
            return false;
        }

        Pist pist = pistler.getir(indeks);
        pist.durum = PistDurumu.BAKIMDA;
        pist.aktifUcusKodu = "YOK";
        kaydet();
        return true;
    }

    // bos veya tekrar eden deger eklenmez
    private boolean benzersizEkle(DinamikDizi<String> dizi, String deger) {
        if (deger == null || deger.trim().isEmpty()) {
            return false;
        }
        // ";" dosyada alan ayiricisi, degerin icinde olursa satir bozulur
        if (deger.contains(";")) {
            return false;
        }

        String temiz = deger.trim();
        for (int i = 0; i < dizi.boyut(); i++) {
            if (dizi.getir(i).equals(temiz)) {
                return false;
            }
        }
        dizi.ekle(temiz);
        kaydet();
        return true;
    }

    public boolean havayoluEkle(String havayolu) {
        return benzersizEkle(havayollari, havayolu);
    }

    public boolean sehirEkle(String sehir) {
        return benzersizEkle(sehirler, sehir);
    }

    public boolean ucakIdEkle(String ucakId) {
        return benzersizEkle(ucakIdleri, ucakId);
    }

    public boolean saatEkle(String saat) {
        return benzersizEkle(saatler, saat);
    }

    // ucus eklerken kullaniciya sectirmek icin sehirleri yazdirir
    public void sehirleriGoster() {
        System.out.println("\n-- Havalimanlari --");
        for (int i = 0; i < sehirler.boyut(); i++) {
            System.out.println((i + 1) + ") " + sehirler.getir(i));
        }
    }

    // havayolu sirketlerini yazdirir
    public void havayollariniGoster() {
        System.out.println("\n-- Havayolu Sirketleri --");
        for (int i = 0; i < havayollari.boyut(); i++) {
            System.out.println((i + 1) + ") " + havayollari.getir(i));
        }
    }

    // kayitli ucak ID'lerini yazdirir
    public void ucakIdleriniGoster() {
        System.out.println("\n-- Ucak ID'leri --");
        for (int i = 0; i < ucakIdleri.boyut(); i++) {
            System.out.println((i + 1) + ") " + ucakIdleri.getir(i));
        }
    }
}
