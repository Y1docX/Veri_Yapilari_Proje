package airbridge;

import airbridge.model.UcusNode;
import java.util.Locale;

// Ucus alanlari icin ortak dogrulama ve normallestirme.
// Veri katmani, konsol ve FX ayni kurallari kullansin diye tek yerde.
public final class UcusKurallari {

    public static final String SAAT_HATASI = "Saatler SS:DD biciminde olmali (00:00 - 23:59).";

    private UcusKurallari() {
    }

    // " tk1 " -> "TK1". Locale.ROOT: Turkce yerelde "i" -> "İ" olmasin
    public static String ucusKoduNormalle(String kod) {
        if (kod == null) {
            return null;
        }
        String temiz = kod.trim().toUpperCase(Locale.ROOT);
        if (temiz.isEmpty() || temiz.contains(";")) {
            return null;
        }
        for (int i = 0; i < temiz.length(); i++) {
            if (Character.isWhitespace(temiz.charAt(i))) {
                return null;
            }
        }
        return temiz;
    }

    // "9:30" -> "09:30"; saat 1-2 hane, dakika 2 hane, 00:00 - 23:59
    public static String saatNormalle(String saat) {
        if (saat == null) {
            return null;
        }
        String[] parca = saat.trim().split(":", -1);
        if (parca.length != 2 || parca[1].length() != 2) {
            return null;
        }
        int sa = sayiyaCevir(parca[0], 1, 2);
        int dk = sayiyaCevir(parca[1], 2, 2);
        if (sa < 0 || sa > 23 || dk < 0 || dk > 59) {
            return null;
        }
        return ikiHane(sa) + ":" + ikiHane(dk);
    }

    // "8.12.2026" -> "08.12.2026"; gun/ay 1-2 hane, yil 4 hane, takvimde olan bir gun
    public static String tarihNormalle(String tarih) {
        if (tarih == null) {
            return null;
        }
        String[] parca = tarih.trim().split("\\.", -1);
        if (parca.length != 3) {
            return null;
        }
        int gun = sayiyaCevir(parca[0], 1, 2);
        int ay = sayiyaCevir(parca[1], 1, 2);
        int yil = sayiyaCevir(parca[2], 4, 4);
        if (gun < 1 || ay < 1 || ay > 12 || yil < 0 || gun > ayinGunSayisi(ay, yil)) {
            return null;
        }
        return ikiHane(gun) + "." + ikiHane(ay) + "." + parca[2];
    }

    // BST anahtari: YYYYAAGGSSDD. Bozuk tarih/saat en sona gitsin diye Long.MAX_VALUE
    public static long zamanAnahtari(String tarih, String saat) {
        String t = tarihNormalle(tarih);
        String s = saatNormalle(saat);
        if (t == null || s == null) {
            return Long.MAX_VALUE;
        }
        // t = "GG.AA.YYYY", s = "SS:DD"
        String anahtar = t.substring(6, 10) + t.substring(3, 5) + t.substring(0, 2) + s.substring(0, 2) + s.substring(3, 5);
        return Long.parseLong(anahtar);
    }

    // null = gecerli, degilse kullaniciya gosterilecek mesaj. Dugumu degistirmez.
    public static String ucusHatasi(UcusNode u) {
        if (u == null) {
            return "Ucus bilgisi bos.";
        }
        String[] alanlar = {
            u.ucusKodu, u.ucakId, u.havayolu, u.kalkisYeri,
            u.varisYeri, u.tarih, u.kalkisSaati, u.varisSaati
        };
        for (String alan : alanlar) {
            if (alan == null || alan.trim().isEmpty()) {
                return "Tum alanlar doldurulmali.";
            }
        }
        // ';' dosyada alan ayiraci, satir sonu kayit ayiraci: ikisi de satiri bozar
        for (String alan : alanlar) {
            if (alan.contains(";") || alan.contains("\n") || alan.contains("\r")) {
                return "Alanlarda ';' karakteri kullanilamaz.";
            }
        }
        if (ucusKoduNormalle(u.ucusKodu) == null) {
            return "Ucus kodu bosluk iceremez.";
        }
        if (tarihNormalle(u.tarih) == null) {
            return "Tarih GG.AA.YYYY biciminde ve gercek bir gun olmali.";
        }
        if (saatNormalle(u.kalkisSaati) == null || saatNormalle(u.varisSaati) == null) {
            return SAAT_HATASI;
        }
        if (u.kalkisYeri.trim().equalsIgnoreCase(u.varisYeri.trim())) {
            return "Kalkis ve varis yeri ayni olamaz.";
        }
        return null;
    }

    // Yalniz ASCII rakam kabul eder, hane sayisi uymazsa -1
    private static int sayiyaCevir(String metin, int enAzHane, int enCokHane) {
        if (metin.length() < enAzHane || metin.length() > enCokHane) {
            return -1;
        }
        int sonuc = 0;
        for (int i = 0; i < metin.length(); i++) {
            char c = metin.charAt(i);
            if (c < '0' || c > '9') {
                return -1;
            }
            sonuc = sonuc * 10 + (c - '0');
        }
        return sonuc;
    }

    private static String ikiHane(int sayi) {
        return (sayi < 10 ? "0" : "") + sayi;
    }

    private static int ayinGunSayisi(int ay, int yil) {
        if (ay == 2) {
            boolean artikYil = (yil % 4 == 0 && yil % 100 != 0) || yil % 400 == 0;
            return artikYil ? 29 : 28;
        }
        if (ay == 4 || ay == 6 || ay == 9 || ay == 11) {
            return 30;
        }
        return 31;
    }
}
