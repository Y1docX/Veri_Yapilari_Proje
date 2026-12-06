package tasarim;

import java.util.List;

// Ornek veriler (sadece gorsel prototip icin, projenin veri dosyalarina dokunmaz)
final class Veri {
    private Veri() {
    }

    enum Durum {
        ZAMANINDA("Zamanında", "zamaninda"),
        GECIKMELI("Gecikmeli", "gecikmeli"),
        IPTAL("İptal", "iptal"),
        HAVADA("Havada", "havada"),
        INDI("İndi", "indi");

        final String etiket;
        final String css;

        Durum(String etiket, String css) {
            this.etiket = etiket;
            this.css = css;
        }
    }

    record Ucus(String kod, String havayolu, String ucak, String kalkisKod, String kalkisSehir,
                String varisKod, String varisSehir, String tarih, String kalkis, String varis,
                Durum durum, int yolcu, int kapasite) {

        String rota() {
            return kalkisKod + "  →  " + varisKod;
        }

        String sehirler() {
            return kalkisSehir + " – " + varisSehir;
        }

        String havayoluKisa() {
            String[] p = havayolu.split(" ");
            return p.length > 1 ? "" + p[0].charAt(0) + p[1].charAt(0) : havayolu.substring(0, 2).toUpperCase();
        }
    }

    record Yolcu(String ad, String tc, String bilet, String koltuk) {
        String maskeliTc() {
            return "•••••••" + tc.substring(tc.length() - 4);
        }

        String basHarfler() {
            String[] p = ad.split(" ");
            return "" + p[0].charAt(0) + p[p.length - 1].charAt(0);
        }
    }

    static final List<Ucus> UCUSLAR = List.of(
            new Ucus("TK2026", "Türk Hava Yolları", "TC-JRO", "IST", "İstanbul", "ESB", "Ankara",
                    "08.12.2026", "08:30", "09:35", Durum.ZAMANINDA, 41, 72),
            new Ucus("PC1453", "Pegasus", "TC-NBI", "ADB", "İzmir", "IST", "İstanbul",
                    "08.12.2026", "07:30", "08:40", Durum.HAVADA, 66, 72),
            new Ucus("AJ3071", "AJet", "TC-JHK", "ESB", "Ankara", "AYT", "Antalya",
                    "08.12.2026", "12:00", "13:20", Durum.GECIKMELI, 58, 72),
            new Ucus("XQ7720", "SunExpress", "TC-SNN", "AYT", "Antalya", "ADB", "İzmir",
                    "08.12.2026", "14:30", "15:40", Durum.ZAMANINDA, 37, 72),
            new Ucus("TK2541", "Türk Hava Yolları", "TC-LAE", "MLX", "Malatya", "IST", "İstanbul",
                    "08.12.2026", "18:00", "19:50", Durum.ZAMANINDA, 70, 72),
            new Ucus("PC2210", "Pegasus", "TC-JRO", "IST", "İstanbul", "MLX", "Malatya",
                    "08.12.2026", "21:45", "23:30", Durum.IPTAL, 0, 72),
            new Ucus("AJ1188", "AJet", "TC-NBI", "IST", "İstanbul", "ADB", "İzmir",
                    "08.12.2026", "23:15", "00:25", Durum.ZAMANINDA, 52, 72),
            new Ucus("TK1907", "Türk Hava Yolları", "TC-JHK", "ESB", "Ankara", "IST", "İstanbul",
                    "08.12.2026", "05:40", "06:45", Durum.INDI, 64, 72));

    static final List<Yolcu> YOLCULAR = List.of(
            new Yolcu("Ali Yılmaz", "12345678901", "TK-48213", "1A"),
            new Yolcu("Ayşe Kaya", "23456789012", "TK-48214", "1B"),
            new Yolcu("Mehmet Öztürk", "34567890123", "TK-48215", "2C"),
            new Yolcu("Zeynep Arslan", "45678901234", "TK-48216", "3A"),
            new Yolcu("Emre Şahin", "56789012345", "TK-48217", "4D"),
            new Yolcu("Elif Doğan", "67890123456", "TK-48218", "5F"),
            new Yolcu("Burak Çelik", "78901234567", "TK-48219", "7C"),
            new Yolcu("Selin Aydın", "89012345678", "TK-48220", "8B"),
            new Yolcu("Can Yıldız", "90123456789", "TK-48221", "9E"),
            new Yolcu("Deniz Koç", "11223344556", "TK-48222", "10A"));

    static Ucus ucus(String kod) {
        return UCUSLAR.stream().filter(u -> u.kod().equals(kod)).findFirst().orElseThrow();
    }

    static int toplamYolcu() {
        return UCUSLAR.stream().mapToInt(Ucus::yolcu).sum();
    }
}
