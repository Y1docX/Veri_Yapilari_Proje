package airbridge.datastructures;

import airbridge.model.Pist;

// Proje formundaki sabit diziler (Array) ve pist yonetimi
public class PistVeDiziler {
    // ucus eklerken kullanicinin sececegi sabit veriler
    private String[] havayollari = {"Turk Hava Yollari", "Pegasus", "AJet", "SunExpress"};
    private String[] sehirler = {"IST - Istanbul", "ESB - Ankara", "ADB - Izmir", "MLX - Malatya", "AYT - Antalya"};
    private String[] ucakIdleri = {"TC-JRO", "TC-NBI", "TC-JHK", "TC-SNN", "TC-LAE"};
    private String[] saatler = {"06:00", "08:30", "12:00", "14:30", "18:00", "21:45", "23:15"};

    // havalimanindaki pistleri tutan sabit boyutlu dizi
    private Pist[] pistler;

    public PistVeDiziler(int pistSayisi) {
        pistler = new Pist[pistSayisi];

        // pistleri Pist-1, Pist-2 ... seklinde olusturup diziye yerlestir
        for (int i = 0; i < pistler.length; i++) {
            pistler[i] = new Pist(i + 1, "Pist-" + (i + 1));
        }
    }

    // Main veya UcusBagliListe yeni ucus eklerken sehirleri listelemek icin kullanir
    public String[] getSehirler() {
        return sehirler;
    }

    // yeni ucus eklenirken havayollarini listelemek icin diziyi dondurur
    public String[] getHavayollari() {
        return havayollari;
    }

    // tum pistlerin durumunu alt alta ekrana yazdirir
    public void pistleriGoster() {
        System.out.println("\n-- Pist Durumlari --");
        for (int i = 0; i < pistler.length; i++) {
            String durum = "Dolu";
            if (pistler[i].bakimda) {
                durum = "Bakimda";
            } else if (pistler[i].musaitMi) {
                durum = "Musait";
            }

            System.out.println(pistler[i].pistNo + ") " + pistler[i].pistKodu
                    + " | Durum: " + durum
                    + " | Ucus: " + pistler[i].aktifUcusKodu);
        }
    }

    // pist numarasina gore pisti bulup musait/dolu yapar, doluysa ucus kodunu yazar
    public boolean pistDurumuDegistir(int pistNo, boolean yeniDurum, String ucusKodu) {
        for (int i = 0; i < pistler.length; i++) {
            if (pistler[i].pistNo == pistNo) {
                // bakimdaki pist dolu yapilamaz, sadece musait yapilarak bakimdan cikarilir
                if (pistler[i].bakimda && !yeniDurum) {
                    return false;
                }

                pistler[i].bakimda = false;
                pistler[i].musaitMi = yeniDurum;
                if (yeniDurum) {
                    pistler[i].aktifUcusKodu = "YOK"; // pist bossa uzerinde ucus kalmaz
                } else {
                    pistler[i].aktifUcusKodu = ucusKodu;
                }
                return true;
            }
        }
        return false; // boyle bir pist yok
    }

    // yeni ucus icin dizideki ilk musait pistin numarasini dondurur, yoksa -1
    public int bosPistBul() {
        for (int i = 0; i < pistler.length; i++) {
            if (pistler[i].musaitMi == true) {
                return pistler[i].pistNo;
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

    // pisti bakima alir, uzerindeki ucus varsa kaldirir
    public boolean pistiBakimaAl(int pistNo) {
        for (int i = 0; i < pistler.length; i++) {
            if (pistler[i].pistNo == pistNo) {
                pistler[i].bakimda = true;
                pistler[i].musaitMi = false;
                pistler[i].aktifUcusKodu = "YOK";
                return true;
            }
        }
        return false;
    }

    // ucus eklerken kullaniciya sectirmek icin sehirleri yazdirir
    public void sehirleriGoster() {
        System.out.println("\n-- Havalimanlari --");
        for (int i = 0; i < sehirler.length; i++) {
            System.out.println((i + 1) + ") " + sehirler[i]);
        }
    }

    // havayolu sirketlerini yazdirir
    public void havayollariniGoster() {
        System.out.println("\n-- Havayolu Sirketleri --");
        for (int i = 0; i < havayollari.length; i++) {
            System.out.println((i + 1) + ") " + havayollari[i]);
        }
    }

    // kayitli ucak ID'lerini yazdirir
    public void ucakIdleriniGoster() {
        System.out.println("\n-- Ucak ID'leri --");
        for (int i = 0; i < ucakIdleri.length; i++) {
            System.out.println((i + 1) + ") " + ucakIdleri[i]);
        }
    }
}
