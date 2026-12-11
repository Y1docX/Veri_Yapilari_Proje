package airbridge;

import java.util.Locale;

// YolcuKurallari dogrulama yardimcilarini elle kontrol eden basit test (kutuphane kullanmadan)
// Calistirma: javac -d out -sourcepath src test/airbridge/YolcuKurallariTest.java && java -cp out airbridge.YolcuKurallariTest
public class YolcuKurallariTest {
    static int toplam = 0;
    static int hataSayisi = 0;

    static void kontrol(String ad, boolean sonuc) {
        toplam++;
        System.out.println((sonuc ? "GECTI  " : "KALDI  ") + ad);
        if (!sonuc) {
            hataSayisi++;
        }
    }

    public static void main(String[] args) {
        // kimlik
        kontrol("11 haneli TC gecerli", YolcuKurallari.kimlikGecerliMi("12345678901"));
        kontrol("10 haneli TC gecersiz", !YolcuKurallari.kimlikGecerliMi("1234567890"));
        kontrol("12 haneli TC gecersiz", !YolcuKurallari.kimlikGecerliMi("123456789012"));
        kontrol("11 hane kirpilarak gecerli", YolcuKurallari.kimlikGecerliMi("  12345678901 "));
        kontrol("7 karakterli pasaport gecerli", YolcuKurallari.kimlikGecerliMi("AB12345"));
        kontrol("6 ve 9 karakterli pasaport gecerli",
                YolcuKurallari.kimlikGecerliMi("AB1234") && YolcuKurallari.kimlikGecerliMi("AB1234567"));
        kontrol("10 karakterli pasaport gecersiz", !YolcuKurallari.kimlikGecerliMi("AB12345678"));
        kontrol("'-' iceren pasaport gecersiz", !YolcuKurallari.kimlikGecerliMi("AB-123"));
        kontrol("kisa 'ZZZ' gecersiz", !YolcuKurallari.kimlikGecerliMi("ZZZ"));
        kontrol("Turkce harfli pasaport gecersiz", !YolcuKurallari.kimlikGecerliMi("ABCDEĞ1"));
        kontrol("null ve bos kimlik gecersiz",
                !YolcuKurallari.kimlikGecerliMi(null) && !YolcuKurallari.kimlikGecerliMi("   "));

        // bilet
        kontrol("'B1' bilet gecerli", YolcuKurallari.biletGecerliMi("B1"));
        kontrol("'TK-2026-001' bilet gecerli", YolcuKurallari.biletGecerliMi("TK-2026-001"));
        kontrol("1 karakterli bilet gecersiz", !YolcuKurallari.biletGecerliMi("B"));
        kontrol("20 karakter gecerli, 21 gecersiz",
                YolcuKurallari.biletGecerliMi("A".repeat(20)) && !YolcuKurallari.biletGecerliMi("A".repeat(21)));
        kontrol("bosluk veya ozel karakter iceren bilet gecersiz",
                !YolcuKurallari.biletGecerliMi("B 1") && !YolcuKurallari.biletGecerliMi("B_1")
                && !YolcuKurallari.biletGecerliMi("B1;"));
        kontrol("bilet kirpilarak gecerli", YolcuKurallari.biletGecerliMi(" B1 "));
        kontrol("null bilet gecersiz", !YolcuKurallari.biletGecerliMi(null));

        // koltuk
        kontrol("'1a' -> '1A'", "1A".equals(YolcuKurallari.koltukNormalle("1a")));
        kontrol("'12F' kabul", "12F".equals(YolcuKurallari.koltukNormalle("12F")));
        kontrol("kirpma: ' 7c ' -> '7C'", "7C".equals(YolcuKurallari.koltukNormalle(" 7c ")));
        kontrol("'13A' null", YolcuKurallari.koltukNormalle("13A") == null);
        kontrol("'0A' null", YolcuKurallari.koltukNormalle("0A") == null);
        kontrol("'7G' null", YolcuKurallari.koltukNormalle("7G") == null);
        kontrol("'07C' null", YolcuKurallari.koltukNormalle("07C") == null);
        kontrol("'ZZZ999' null", YolcuKurallari.koltukNormalle("ZZZ999") == null);
        kontrol("null ve bos koltuk null",
                YolcuKurallari.koltukNormalle(null) == null && YolcuKurallari.koltukNormalle("") == null);

        // tum 72 koltuk gecerli, kapasite sabiti tutarli
        int gecerli = 0;
        for (int sira = 1; sira <= YolcuKurallari.SIRA_SAYISI; sira++) {
            for (int i = 0; i < YolcuKurallari.KOLTUK_HARFLERI.length(); i++) {
                if (YolcuKurallari.koltukNormalle(sira + "" + YolcuKurallari.KOLTUK_HARFLERI.charAt(i)) != null) {
                    gecerli++;
                }
            }
        }
        kontrol("72 gecerli koltuk = KAPASITE",
                gecerli == 72 && YolcuKurallari.KAPASITE == 72
                && YolcuKurallari.KAPASITE == YolcuKurallari.SIRA_SAYISI * YolcuKurallari.KOLTUK_HARFLERI.length());

        // Turkce yerelde '1i' -> '1I' (noktasiz) olmamali; zaten gecersiz harf oldugu icin null
        Locale eski = Locale.getDefault();
        Locale.setDefault(Locale.forLanguageTag("tr-TR"));
        boolean turkceYerelNull = YolcuKurallari.koltukNormalle("1i") == null
                && "1A".equals(YolcuKurallari.koltukNormalle("1a"));
        Locale.setDefault(eski);
        kontrol("tr-TR yerelde '1i' null, '1a' -> '1A'", turkceYerelNull);

        System.out.println("\nToplam: " + toplam + ", gecen: " + (toplam - hataSayisi) + ", kalan: " + hataSayisi);
        System.out.println(hataSayisi == 0 ? "Tum testler gecti." : "Hata sayisi: " + hataSayisi);
        if (hataSayisi > 0) {
            System.exit(1);
        }
    }
}
