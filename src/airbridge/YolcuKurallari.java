package airbridge;

import java.util.Locale;

// Yolcu alanlarinin ortak dogrulama kurallari (veri katmani, FX ve konsol ayni yardimcilari cagirir).
// Hepsi static; mesaj metinleri arayuzde / YolcuBagliListe.EklemeSonucu'nda kalir.
public final class YolcuKurallari {
    public static final int SIRA_SAYISI = 12;
    public static final String KOLTUK_HARFLERI = "ABCDEF";
    public static final int KAPASITE = SIRA_SAYISI * KOLTUK_HARFLERI.length(); // 72

    private YolcuKurallari() {
    }

    // Kirpilmis deger: 11 rakam (TC) VEYA 6-9 ASCII harf/rakam (pasaport)
    public static boolean kimlikGecerliMi(String tcVeyaPasaport) {
        if (tcVeyaPasaport == null) {
            return false;
        }
        String kimlik = tcVeyaPasaport.strip();
        int uzunluk = kimlik.length();
        if (uzunluk == 11) {
            return sadeceRakamMi(kimlik);
        }
        if (uzunluk < 6 || uzunluk > 9) {
            return false;
        }
        for (int i = 0; i < uzunluk; i++) {
            if (!asciiHarfMi(kimlik.charAt(i)) && !asciiRakamMi(kimlik.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    // Kirpilmis deger: 2-20 karakter, yalniz ASCII harf, rakam ve '-'
    public static boolean biletGecerliMi(String biletNo) {
        if (biletNo == null) {
            return false;
        }
        String bilet = biletNo.strip();
        if (bilet.length() < 2 || bilet.length() > 20) {
            return false;
        }
        for (int i = 0; i < bilet.length(); i++) {
            char c = bilet.charAt(i);
            if (!asciiHarfMi(c) && !asciiRakamMi(c) && c != '-') {
                return false;
            }
        }
        return true;
    }

    // Kirpar, buyuk harfe cevirir; 1A..12F degilse null doner ("07C" de null)
    public static String koltukNormalle(String koltukNo) {
        if (koltukNo == null) {
            return null;
        }
        // Locale.ROOT: Turkce sistemde "1i" -> "1İ" olmasin
        String koltuk = koltukNo.strip().toUpperCase(Locale.ROOT);
        if (koltuk.length() < 2 || koltuk.length() > 3) {
            return null;
        }
        String siraMetni = koltuk.substring(0, koltuk.length() - 1);
        char harf = koltuk.charAt(koltuk.length() - 1);
        if (KOLTUK_HARFLERI.indexOf(harf) < 0 || !sadeceRakamMi(siraMetni) || siraMetni.charAt(0) == '0') {
            return null;
        }
        int sira = Integer.parseInt(siraMetni);
        return (sira <= SIRA_SAYISI) ? koltuk : null;
    }

    private static boolean sadeceRakamMi(String metin) {
        for (int i = 0; i < metin.length(); i++) {
            if (!asciiRakamMi(metin.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    // Character.isDigit Unicode rakamlari da kabul eder; burada yalniz ASCII istiyoruz
    private static boolean asciiRakamMi(char c) {
        return c >= '0' && c <= '9';
    }

    private static boolean asciiHarfMi(char c) {
        return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z');
    }
}
