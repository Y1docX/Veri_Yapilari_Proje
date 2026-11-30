package airbridge.datastructures;

import airbridge.model.KuyrukNode;
import airbridge.model.Pist;
import airbridge.model.PistDurumu;

// Proje formundaki dinamik diziler (DinamikDizi) ve pist yonetimi
public class PistVeDiziler {
    // ucus eklerken kullanicinin sececegi veriler, sonradan yenisi eklenebilir
    private DinamikDizi<String> havayollari = new DinamikDizi<>();
    private DinamikDizi<String> sehirler = new DinamikDizi<>();
    private DinamikDizi<String> ucakIdleri = new DinamikDizi<>();
    private DinamikDizi<String> saatler = new DinamikDizi<>();

    // havalimanindaki pistleri tutan buyuyen dizi
    private DinamikDizi<Pist> pistler = new DinamikDizi<>();
    private int sonPistNo = 0; // silinen pistin numarasi tekrar verilmesin

    public PistVeDiziler(int pistSayisi) {
        String[] ilkHavayollari = {"Turk Hava Yollari", "Pegasus", "AJet", "SunExpress"};
        String[] ilkSehirler = {"IST - Istanbul", "ESB - Ankara", "ADB - Izmir", "MLX - Malatya", "AYT - Antalya"};
        String[] ilkUcakIdleri = {"TC-JRO", "TC-NBI", "TC-JHK", "TC-SNN", "TC-LAE"};
        String[] ilkSaatler = {"06:00", "08:30", "12:00", "14:30", "18:00", "21:45", "23:15"};

        for (String deger : ilkHavayollari) {
            havayollari.ekle(deger);
        }
        for (String deger : ilkSehirler) {
            sehirler.ekle(deger);
        }
        for (String deger : ilkUcakIdleri) {
            ucakIdleri.ekle(deger);
        }
        for (String deger : ilkSaatler) {
            saatler.ekle(deger);
        }

        // pistleri Pist-1, Pist-2 ... seklinde olustur
        for (int i = 0; i < pistSayisi; i++) {
            pistEkle();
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
        return pistler.sil(indeks);
    }

    public int pistSayisi() {
        return pistler.boyut();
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
        // bakimdaki pist dolu yapilamaz, sadece musait yapilarak bakimdan cikarilir
        if (pist.durum == PistDurumu.BAKIMDA && !yeniDurum) {
            return false;
        }

        if (yeniDurum) {
            pist.durum = PistDurumu.MUSAIT;
            pist.aktifUcusKodu = "YOK"; // pist bossa uzerinde ucus kalmaz
        } else {
            pist.durum = PistDurumu.DOLU;
            pist.aktifUcusKodu = ucusKodu;
        }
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

        pistDurumuDegistir(bosPist, false, ucusKodu);
        return bosPist;
    }

    // kuyrugun basindaki ucaga bos pist verir, ikisi de yoksa -1
    public int siradakineIzinVer(PistKuyrugu kuyruk) {
        if (kuyruk.siradakiUcus() == null || bosPistBul() == -1) {
            return -1; // pist yoksa ucak kuyruktan cikarilmaz
        }

        KuyrukNode ucak = kuyruk.siradanCikar();
        return ucusaPistAta(ucak.ucusKodu);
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
        return true;
    }

    // bos veya tekrar eden deger eklenmez
    private boolean benzersizEkle(DinamikDizi<String> dizi, String deger) {
        if (deger == null || deger.trim().isEmpty()) {
            return false;
        }

        String temiz = deger.trim();
        for (int i = 0; i < dizi.boyut(); i++) {
            if (dizi.getir(i).equals(temiz)) {
                return false;
            }
        }
        dizi.ekle(temiz);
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
