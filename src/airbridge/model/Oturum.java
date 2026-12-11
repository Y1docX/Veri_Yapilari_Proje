package airbridge.model;

import java.util.Locale;

// Giris yapan kullanici: ekranlar arasinda e-posta ile ad birlikte tasinir. Sifre burada tutulmaz.
public class Oturum {
    private static final Locale TR = Locale.forLanguageTag("tr");

    public final String eposta;
    public final String adSoyad;

    public Oturum(String eposta, String adSoyad) {
        this.eposta = eposta;
        this.adSoyad = adSoyad;
    }

    // "Ayşe Yılmaz" -> "AY" (ilk ve son kelimenin ilk harfi); tek kelime -> ilk 2 harf; bos -> "?"
    public String basHarfler() {
        String ad = adSoyad == null ? "" : adSoyad.strip();
        if (ad.isEmpty()) {
            return "?";
        }
        String[] kelimeler = ad.split("\\s+");
        String harfler = kelimeler.length == 1
                ? bastan(kelimeler[0], 2)
                : bastan(kelimeler[0], 1) + bastan(kelimeler[kelimeler.length - 1], 1);
        // Turkce buyutme: i -> İ, ı -> I
        return harfler.toUpperCase(TR);
    }

    // ilk n karakter (harf sayisindan kisaysa hepsi); emoji gibi iki parcali karakter bolunmesin diye kod noktasiyla
    private static String bastan(String s, int n) {
        int adet = Math.min(n, s.codePointCount(0, s.length()));
        return s.substring(0, s.offsetByCodePoints(0, adet));
    }
}
