package airbridge;

import airbridge.datastructures.DinamikDizi;
import airbridge.model.Hesap;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.text.Normalizer;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

// Hesap olusturma, giris ve hesaplar.abg dosyasi. Arayuzden bagimsiz, test edilebilir.
// Satir bicimi: HESAP;eposta;adSoyad;iterasyon;saltHex;hashHex[;kurtarmaSaltHex;kurtarmaHashHex]
// (6 alanli eski satir kurtarma kodu olmayan hesaptir, gecerlidir)
// Hatali giris kilidi e-posta bazlidir ve YALNIZ bellekte tutulur: program kapaninca sifirlanir.
public class KullaniciYoneticisi {
    public static final String VARSAYILAN_DOSYA = "hesaplar.abg";

    public static final String HATA_GENEL = "E-posta veya şifre hatalı.";
    public static final String HATA_ZATEN_VAR = "Bu e-posta ile zaten bir hesap var.";
    public static final String HATA_DOSYA = "Hesap dosyası okunamadı (hesaplar.abg). "
            + "Veriler silinmesin diye dosyaya yazılmıyor; dosyayı kontrol edin.";
    // hesap yok, kodu yok ya da kod yanlis: hepsi ayni mesaj ki hesabin varligi sizmasin
    public static final String HATA_KURTARMA = "E-posta veya kurtarma kodu hatalı.";
    private static final String HATA_SIFRE_YAZMA = "Şifre kaydedilemedi: hesap dosyasına yazılamadı.";

    static final int ITERASYON = 120_000;
    static final int EN_AZ_ITERASYON = 100_000;
    static final int EN_COK_ITERASYON = 10_000_000; // bozuk/kotu niyetli dosya programi kilitlemesin
    static final int SALT_BAYT = 16;
    static final int HASH_BIT = 256;
    static final int MAKS_HATALI_DENEME = 5;
    static final long KILIT_MS = 30_000;
    static final int KILIT_TABLO_MAX = 100; // bellek sinirsiz buyumesin
    // I, O, 0, 1 yok: kagittan okunup yazilirken birbirine karismasin
    static final String KOD_ALFABE = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    static final int KOD_UZUNLUK = 16;

    static final int SIFRE_EN_AZ = 8;
    // Arayuz de yazarken ayni sinirlari uygular (tek kaynak)
    public static final int EPOSTA_MAX = 100;
    public static final int SIFRE_MAX = 64;
    public static final int AD_MAX = 50;
    // Sifre dosyaya yalniz hash olarak yazilir, bu yuzden ';' dahil tum klavye isaretleri serbest
    static final String SIFRE_OZEL = "!\"#$%&'()*+,-./:;<=>?@[\\]^_`{|}~";
    private static final String SIFRE_OZEL_LISTE = "! \" # $ % & ' ( ) * + , - . / : ; < = > ? @ [ \\ ] ^ _ ` { | } ~";

    // kucuk harfle karsilastirilir
    private static final String[] YAYGIN_SIFRELER = {
            "12345678", "123456789", "1234567890", "11111111", "00000000", "87654321",
            "password", "password1", "password123", "passw0rd", "qwerty123", "qwertyuiop",
            "qwe123456", "asdf1234", "abc12345", "abcd1234", "iloveyou", "welcome1", "letmein1",
            "sifre123", "sifre1234", "şifre123", "parola123", "parola1", "admin123", "admin1234",
            "airbridge1", "airbridge123", "galatasaray1", "fenerbahce1", "besiktas1"};

    private static final String TR_HARFLER = "çğıöşüÇĞİÖŞÜ";
    private static final String TR_KARSILIK = "cgiosuCGIOSU";
    private static final char[] HEX = "0123456789abcdef".toCharArray();
    private static final SecureRandom RASTGELE = new SecureRandom();
    // olmayan hesapta da ayni sure harcansin diye kullanilir
    private static final byte[] SAHTE_SALT = rastgeleBayt(SALT_BAYT);

    // Test kilit suresini beklemeden ilerletebilsin diye zaman disaridan verilebilir
    interface Saat {
        long simdiMs();
    }

    // Bir e-postanin hatali deneme sayisi ve kilidi
    private static final class KilitKaydi {
        final String eposta;
        int hataliDeneme;
        long kilitBitisMs;

        KilitKaydi(String eposta) {
            this.eposta = eposta;
        }
    }

    // static: cikis yapip giris ekrani yeniden kurulunca (yeni yonetici) kilit sifirlanmasin
    private static DinamikDizi<KilitKaydi> kilitler = new DinamikDizi<>();
    // Tablo hatali kayitlarla doluyken yeni e-postalar tek tek izlenemez; hepsi bu ortak sayaci kullanir.
    // Boylece 100 farkli e-posta ile tablo doldurulup sinirsiz deneme yapilamaz.
    private static final KilitKaydi bilinmeyenler = new KilitKaydi("(izlenmeyen e-postalar)");

    private final Path dosya;
    private final Saat saat;
    private DinamikDizi<Hesap> hesaplar = new DinamikDizi<>();
    // ayristirilamayan satirlar: kayitta aynen geri yazilir ki elle bozulmus hesap kalici silinmesin
    private DinamikDizi<String> bozukSatirlar = new DinamikDizi<>();
    private boolean dosyaOkunamadi;
    private String sonHata;
    // kullaniciya bir kez gosterilecek duz kurtarma kodu; okununca silinir, dosyaya hic yazilmaz
    private String gosterilecekKod;

    public KullaniciYoneticisi() {
        this(Path.of(VARSAYILAN_DOSYA));
    }

    public KullaniciYoneticisi(Path dosya) {
        this(dosya, System::currentTimeMillis);
    }

    KullaniciYoneticisi(Path dosya, Saat saat) {
        this.dosya = dosya;
        this.saat = saat;
        yukle();
        if (bozukSatirlar.boyut() > 0) {
            System.err.println(dosya + ": " + bozukSatirlar.boyut()
                    + " satir okunamadi; silinmedi, dosyada aynen korunuyor.");
        }
    }

    // Testler birbirinin kilidinden etkilenmesin diye
    static void kilitleriSifirla() {
        kilitler = new DinamikDizi<>();
        bilinmeyenler.hataliDeneme = 0;
        bilinmeyenler.kilitBitisMs = 0;
    }

    static int kilitKayitSayisi() {
        return kilitler.boyut();
    }

    // ---------- sorgular ----------

    public int hesapSayisi() {
        return hesaplar.boyut();
    }

    public String sonHata() {
        return sonHata;
    }

    // dosya var ama okunamadiysa mesaj, sorun yoksa null
    public String dosyaHatasi() {
        return dosyaOkunamadi ? HATA_DOSYA : null;
    }

    // Bu e-posta kilitliyse kalan saniye, degilse 0 (bos/bozuk e-posta hic kilitlenmez)
    public int kilitKalanSaniye(String eposta) {
        if (epostaHatasi(eposta) != null) {
            return 0;
        }
        KilitKaydi k = kilitBul(epostaNormallestir(eposta));
        if (k == null) {
            k = bilinmeyenler; // izlenmeyen e-posta: ortak bekleme suresi gosterilir
        }
        long kalan = k.kilitBitisMs - saat.simdiMs();
        if (kalan <= 0) {
            return 0;
        }
        return (int) ((kalan + 999) / 1000);
    }

    // ---------- kayit ve giris ----------

    // Basariliysa null, degilse ilk hata mesaji
    public String hesapOlustur(String adSoyad, String eposta, String sifre, String sifreTekrar) {
        if (dosyaOkunamadi) {
            return HATA_DOSYA;
        }
        String hata = adHatasi(adSoyad);
        if (hata == null) hata = epostaHatasi(eposta);
        if (hata == null) hata = sifreHatasi(sifre, eposta, adSoyad);
        if (hata == null) hata = tekrarHatasi(sifre, sifreTekrar);
        if (hata != null) {
            return hata;
        }
        if (!dosyayiTazele()) {
            return HATA_DOSYA;
        }

        String normalEposta = epostaNormallestir(eposta);
        if (bul(hesaplar, normalEposta) != null) {
            return HATA_ZATEN_VAR;
        }
        byte[] salt = rastgeleBayt(SALT_BAYT);
        Hesap yeni = new Hesap(normalEposta, adNormallestir(adSoyad), ITERASYON, salt,
                hashle(nfc(sifre), salt, ITERASYON));
        String kod = kurtarmaKoduAta(yeni);
        hesaplar.ekle(yeni);
        if (!kaydet()) {
            hesaplar.sil(hesaplar.boyut() - 1); // dosyaya yazilamayan hesap bellekte de kalmasin
            return "Hesap kaydedilemedi: hesap dosyasına yazılamadı.";
        }
        gosterilecekKod = kod;
        return null;
    }

    // Son basarili hesapOlustur/sifreSifirla'nin kodu (XXXX-XXXX-XXXX-XXXX). Bir kez verilir, sonra null.
    public String sonKurtarmaKodu() {
        String kod = gosterilecekKod;
        gosterilecekKod = null;
        return kod;
    }

    // Oturumda gercek adi gostermek icin; hesap yoksa null
    public String adSoyadGetir(String eposta) {
        dosyayiTazele();
        Hesap h = bul(hesaplar, epostaNormallestir(eposta));
        return h == null ? null : h.adSoyad;
    }

    // Basariliysa normallestirilmis e-posta, degilse null (neden: sonHata())
    public String girisYap(String eposta, String sifre) {
        sonHata = null;
        if (dosyaOkunamadi) {
            sonHata = HATA_DOSYA;
            return null;
        }
        boolean epostaBos = eposta == null || eposta.isBlank();
        boolean sifreBos = sifre == null || sifre.isEmpty();
        if (epostaBos || sifreBos) {
            sonHata = epostaBos && sifreBos ? "E-posta ve şifre boş bırakılamaz."
                    : epostaBos ? "E-posta boş bırakılamaz." : "Şifre boş bırakılamaz.";
            return null;
        }
        String bicimHatasi = epostaHatasi(eposta);
        if (bicimHatasi != null) {
            // bicim hatasi hesap varligini sizdirmaz, deneme hakkindan da dusmez
            sonHata = bicimHatasi;
            return null;
        }

        // kilit e-posta bazli; olmayan hesaplar da ayni sekilde sayilir ki hesap varligi sizmasin
        String normalEposta = epostaNormallestir(eposta);
        long simdi = saat.simdiMs();
        String kilitHata = kilitHatasi(eposta, normalEposta, simdi);
        if (kilitHata != null) {
            sonHata = kilitHata;
            return null;
        }
        if (!dosyayiTazele()) {
            sonHata = HATA_DOSYA;
            return null;
        }

        Hesap h = bul(hesaplar, normalEposta);
        String sifreNfc = nfc(sifre);
        // hesap yoksa da hash hesaplanir: yanit suresi hesabin var olup olmadigini belli etmesin
        byte[] hesaplanan = h != null ? hashle(sifreNfc, h.salt, h.iterasyon) : hashle(sifreNfc, SAHTE_SALT, ITERASYON);
        if (h != null && MessageDigest.isEqual(hesaplanan, h.hash)) {
            kilitKaydiSil(normalEposta);
            return h.eposta;
        }
        sonHata = hataliDenemeSay(eposta, normalEposta, simdi, HATA_GENEL);
        return null;
    }

    // ---------- sifre degistirme ve kurtarma kodu ile sifirlama (null = basarili) ----------

    public String sifreDegistir(String eposta, String eskiSifre, String yeniSifre, String yeniTekrar) {
        if (dosyaOkunamadi) {
            return HATA_DOSYA;
        }
        if (eskiSifre == null || eskiSifre.isEmpty()) {
            return "Mevcut şifre boş bırakılamaz.";
        }
        // kural hatalari sifre denenmeden once bakilir ve kilide sayilmaz
        String hata = epostaHatasi(eposta);
        if (hata == null && nfc(yeniSifre).equals(nfc(eskiSifre))) hata = "Yeni şifre eskisiyle aynı olamaz.";
        if (hata == null) hata = sifreHatasi(yeniSifre, eposta, null);
        if (hata == null) hata = tekrarHatasi(yeniSifre, yeniTekrar);
        if (hata != null) {
            return hata;
        }
        String normalEposta = epostaNormallestir(eposta);
        long simdi = saat.simdiMs();
        hata = kilitHatasi(eposta, normalEposta, simdi);
        if (hata != null) {
            return hata;
        }
        if (!dosyayiTazele()) {
            return HATA_DOSYA;
        }
        Hesap h = bul(hesaplar, normalEposta);
        String eskiNfc = nfc(eskiSifre);
        byte[] hesaplanan = h != null ? hashle(eskiNfc, h.salt, h.iterasyon) : hashle(eskiNfc, SAHTE_SALT, ITERASYON);
        if (h == null || !MessageDigest.isEqual(hesaplanan, h.hash)) {
            return hataliDenemeSay(eposta, normalEposta, simdi, "Mevcut şifre hatalı.");
        }
        return yeniSifreyiKaydet(h, eposta, yeniSifre, false); // kurtarma kodu degismez
    }

    public String sifreSifirla(String eposta, String kurtarmaKodu, String yeniSifre, String yeniTekrar) {
        if (dosyaOkunamadi) {
            return HATA_DOSYA;
        }
        // kural hatalari koddan once bakilir ve kilide sayilmaz; ad kurali burada YOK (bkz. yeniSifreyiKaydet)
        String hata = epostaHatasi(eposta);
        if (hata == null) hata = sifreHatasi(yeniSifre, eposta, null);
        if (hata == null) hata = tekrarHatasi(yeniSifre, yeniTekrar);
        if (hata != null) {
            return hata;
        }
        String normalEposta = epostaNormallestir(eposta);
        long simdi = saat.simdiMs();
        hata = kilitHatasi(eposta, normalEposta, simdi);
        if (hata != null) {
            return hata;
        }
        if (!dosyayiTazele()) {
            return HATA_DOSYA;
        }
        Hesap h = bul(hesaplar, normalEposta);
        String kod = kurtarmaKoduNormallestir(kurtarmaKodu);
        String denenen = kod == null ? "-" : kod;
        boolean kodluHesap = h != null && h.kurtarmaSalt != null;
        // hesap ya da kodu yoksa da hash hesaplanir: yanit suresi hesabin varligini belli etmesin
        byte[] hesaplanan = kodluHesap ? hashle(denenen, h.kurtarmaSalt, h.iterasyon)
                : hashle(denenen, SAHTE_SALT, ITERASYON);
        if (!kodluHesap || kod == null || !MessageDigest.isEqual(hesaplanan, h.kurtarmaHash)) {
            return hataliDenemeSay(eposta, normalEposta, simdi, HATA_KURTARMA);
        }
        return yeniSifreyiKaydet(h, eposta, yeniSifre, true); // eski kod gecersiz olur
    }

    // Bosluk ve '-' atilir, buyuk harfe cevrilir; 16 gecerli karakter degilse null
    public static String kurtarmaKoduNormallestir(String kod) {
        if (kod == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder(KOD_UZUNLUK);
        for (int i = 0; i < kod.length(); i++) {
            char c = kod.charAt(i);
            if (c == '-' || Character.isWhitespace(c)) {
                continue;
            }
            char buyuk = c >= 'a' && c <= 'z' ? (char) (c - 32) : c; // Locale'siz: Turkce 'i' sorunu olmasin
            if (KOD_ALFABE.indexOf(buyuk) < 0 || sb.length() == KOD_UZUNLUK) {
                return null;
            }
            sb.append(buyuk);
        }
        return sb.length() == KOD_UZUNLUK ? sb.toString() : null;
    }

    // Sifresi/kodu dogrulanmis hesaba yeni sifre (istenirse yeni kurtarma kodu) yazar
    private String yeniSifreyiKaydet(Hesap h, String eposta, String yeniSifre, boolean kodYenile) {
        // ad kurali dogrulamadan sonra: once bakilsaydi mesaj hesabin varligini ve adini sizdirirdi
        String hata = sifreHatasi(yeniSifre, eposta, h.adSoyad);
        if (hata != null) {
            return hata;
        }
        h.salt = rastgeleBayt(SALT_BAYT);
        h.hash = hashle(nfc(yeniSifre), h.salt, h.iterasyon);
        String kod = kodYenile ? kurtarmaKoduAta(h) : null;
        if (!kaydet()) {
            yukle(); // dosya degismedi: bellek de dosyadaki eski hale doner
            return HATA_SIFRE_YAZMA;
        }
        kilitKaydiSil(h.eposta);
        if (kod != null) {
            gosterilecekKod = kod;
        }
        return null;
    }

    // Yeni kod uretir, hesaba yalniz salt + ozetini koyar; kullaniciya gosterilecek tireli kodu doner
    private static String kurtarmaKoduAta(Hesap h) {
        StringBuilder kod = new StringBuilder(KOD_UZUNLUK + 3);
        for (int i = 0; i < KOD_UZUNLUK; i++) {
            if (i > 0 && i % 4 == 0) {
                kod.append('-');
            }
            kod.append(KOD_ALFABE.charAt(RASTGELE.nextInt(KOD_ALFABE.length())));
        }
        h.kurtarmaSalt = rastgeleBayt(SALT_BAYT);
        // ozet tiresiz bicimden alinir; giriste de kurtarmaKoduNormallestir ayni bicimi uretir
        h.kurtarmaHash = hashle(kurtarmaKoduNormallestir(kod.toString()), h.kurtarmaSalt, h.iterasyon);
        return kod.toString();
    }

    // arayuzdeki geri sayim da ayni metni kullanir
    public String kilitMesaji(String eposta) {
        return "Çok fazla hatalı deneme, " + kilitKalanSaniye(eposta) + " sn sonra tekrar deneyin.";
    }

    // ---------- e-posta bazli kilit tablosu ----------

    // Kilitliyse kilit mesaji, degilse null. Suresi dolmus kilitte yeni 5 hak verilir.
    private String kilitHatasi(String eposta, String normalEposta, long simdi) {
        KilitKaydi kilit = kilitBul(normalEposta);
        if (kilit == null) {
            kilit = bilinmeyenler; // kendi kaydi yoksa ortak bekleme gecerli
        }
        if (kilit.kilitBitisMs > simdi) {
            return kilitMesaji(eposta);
        }
        if (kilit.kilitBitisMs != 0) {
            kilit.kilitBitisMs = 0;
            kilit.hataliDeneme = 0;
        }
        return null;
    }

    // Hatali denemeyi sayar (giris, mevcut sifre ve kurtarma kodu ayni sayaci kullanir); 5. hatada kilitler
    private String hataliDenemeSay(String eposta, String normalEposta, long simdi, String mesaj) {
        KilitKaydi k = kilitKaydiAl(normalEposta, simdi);
        k.hataliDeneme++;
        if (k.hataliDeneme >= MAKS_HATALI_DENEME) {
            k.kilitBitisMs = simdi + KILIT_MS;
            return kilitMesaji(eposta);
        }
        return mesaj;
    }

    private static KilitKaydi kilitBul(String normalEposta) {
        for (int i = 0; i < kilitler.boyut(); i++) {
            if (kilitler.getir(i).eposta.equals(normalEposta)) {
                return kilitler.getir(i);
            }
        }
        return null;
    }

    private static KilitKaydi kilitKaydiAl(String normalEposta, long simdi) {
        KilitKaydi k = kilitBul(normalEposta);
        if (k != null) {
            return k;
        }
        if (kilitler.boyut() >= KILIT_TABLO_MAX) {
            int atilacak = atilacakKilit(simdi);
            if (atilacak == -1) {
                return bilinmeyenler; // hepsinde hatali deneme var: yeni e-posta ortak sayaca yazilir
            }
            kilitler.sil(atilacak);
        }
        k = new KilitKaydi(normalEposta);
        kilitler.ekle(k);
        return k;
    }

    // Tablo doluysa yalniz hatali denemesi kalmamis en eski kayit atilir (sayaci 0 ya da kilidi bitmis,
    // ikisinde de e-posta zaten yeni 5 hak alir). Hatali denemesi olan kayit atilmaz: yoksa 100 farkli
    // e-posta denenerek kurbanin sayaci silinebilirdi. Atilacak kayit yoksa -1.
    private static int atilacakKilit(long simdi) {
        for (int i = 0; i < kilitler.boyut(); i++) {
            KilitKaydi k = kilitler.getir(i);
            boolean kilidiBitti = k.kilitBitisMs != 0 && k.kilitBitisMs <= simdi;
            if (k.hataliDeneme == 0 || kilidiBitti) {
                return i;
            }
        }
        return -1;
    }

    private static void kilitKaydiSil(String normalEposta) {
        for (int i = 0; i < kilitler.boyut(); i++) {
            if (kilitler.getir(i).eposta.equals(normalEposta)) {
                kilitler.sil(i);
                return;
            }
        }
    }

    // ---------- dogrulama (gecerliyse null, degilse Turkce mesaj) ----------

    public static String adNormallestir(String adSoyad) {
        String kirpik = nfc(adSoyad).strip();
        StringBuilder sb = new StringBuilder(kirpik.length());
        for (int i = 0; i < kirpik.length(); i++) {
            char c = kirpik.charAt(i);
            boolean oncekiBosluk = sb.length() > 0 && sb.charAt(sb.length() - 1) == ' ';
            if (c == ' ' && oncekiBosluk) {
                continue; // ardisik bosluklar teke iner
            }
            sb.append(c);
        }
        return sb.toString();
    }

    public static String adHatasi(String adSoyad) {
        String ad = adNormallestir(adSoyad);
        if (ad.isEmpty()) {
            return "Ad soyad boş bırakılamaz.";
        }
        for (int i = 0; i < ad.length(); ) {
            int cp = ad.codePointAt(i);
            i += Character.charCount(cp);
            if (latinHarf(cp) || cp == ' ' || cp == '-' || cp == '\'' || cp == '.') {
                continue;
            }
            if (Character.isISOControl(cp)) {
                return "Ad soyad geçersiz bir kontrol karakteri içeriyor.";
            }
            if (cp >= '0' && cp <= '9') {
                return "Ad soyad rakam içeremez: '" + karakter(cp) + "'.";
            }
            if (Character.isLetter(cp)) {
                return "Ad soyad yalnız Latin harfleri içerebilir: '" + karakter(cp) + "' (" + kod(cp)
                        + ") kullanılamaz.";
            }
            return "Ad soyad yalnızca harf, boşluk, tire, nokta ve kesme işareti içerebilir: '"
                    + karakter(cp) + "' kullanılamaz.";
        }
        int uzunluk = ad.codePointCount(0, ad.length());
        if (uzunluk < 2 || uzunluk > AD_MAX) {
            return "Ad soyad 2 ile " + AD_MAX + " karakter arasında olmalı (şu an " + uzunluk + ").";
        }
        if (!Character.isLetter(ad.codePointAt(0))) {
            return "Ad soyad bir harfle başlamalı.";
        }
        String[] kelimeler = ad.split(" ");
        int harfliKelime = 0;
        for (String k : kelimeler) {
            if (harfIcerir(k)) {
                harfliKelime++;
            }
        }
        if (harfliKelime < 2) {
            return "Adınızı ve soyadınızı birlikte yazın (ör. Ayşe Yılmaz).";
        }
        return null;
    }

    public static String epostaNormallestir(String eposta) {
        return eposta == null ? "" : asciiKucuk(eposta.strip());
    }

    public static String epostaHatasi(String eposta) {
        String e = eposta == null ? "" : eposta.strip();
        if (e.isEmpty()) {
            return "E-posta boş bırakılamaz.";
        }
        String karakterHatasi = epostaKarakterHatasi(e);
        if (karakterHatasi != null) {
            return karakterHatasi;
        }
        e = asciiKucuk(e);
        if (e.length() > EPOSTA_MAX) {
            return "E-posta en fazla " + EPOSTA_MAX + " karakter olabilir (şu an " + e.length() + ").";
        }
        int at = e.indexOf('@');
        if (at < 0) {
            return "E-postada '@' işareti olmalı (ör. ornek@airbridge.com).";
        }
        if (e.indexOf('@', at + 1) >= 0) {
            return "E-postada yalnızca bir '@' işareti olabilir.";
        }
        String yerel = e.substring(0, at);
        String alanAdi = e.substring(at + 1);
        String hata = yerelKisimHatasi(yerel);
        return hata != null ? hata : alanAdiHatasi(alanAdi);
    }

    private static String epostaKarakterHatasi(String e) {
        for (int i = 0; i < e.length(); ) {
            int cp = e.codePointAt(i);
            i += Character.charCount(cp);
            if ((cp >= 'a' && cp <= 'z') || (cp >= 'A' && cp <= 'Z') || (cp >= '0' && cp <= '9')
                    || "._%+-@".indexOf(cp) >= 0) {
                continue;
            }
            if (Character.isWhitespace(cp)) {
                return Character.isISOControl(cp) && cp != '\t'
                        ? "E-posta satır sonu veya kontrol karakteri içeremez."
                        : "E-posta boşluk içeremez.";
            }
            if (Character.isISOControl(cp)) {
                return "E-posta geçersiz bir kontrol karakteri içeriyor.";
            }
            int tr = TR_HARFLER.indexOf(cp);
            if (tr >= 0) {
                return "E-posta Türkçe karakter içeremez: '" + karakter(cp) + "' yerine '"
                        + TR_KARSILIK.charAt(tr) + "' yazın.";
            }
            return "E-posta geçersiz karakter içeriyor: '" + karakter(cp) + "'.";
        }
        return null;
    }

    private static String yerelKisimHatasi(String yerel) {
        if (yerel.isEmpty()) {
            return "E-postada '@' işaretinden önce kullanıcı adı olmalı.";
        }
        if (yerel.length() > 64) {
            return "E-postanın '@' öncesi kısmı en fazla 64 karakter olabilir.";
        }
        if (yerel.startsWith(".") || yerel.endsWith(".")) {
            return "E-postanın '@' öncesi kısmı nokta ile başlayamaz veya bitemez.";
        }
        if (yerel.contains("..")) {
            return "E-postada art arda iki nokta olamaz.";
        }
        return null;
    }

    private static String alanAdiHatasi(String alanAdi) {
        if (alanAdi.isEmpty()) {
            return "E-postada '@' işaretinden sonra alan adı olmalı (ör. airbridge.com).";
        }
        for (int i = 0; i < alanAdi.length(); i++) {
            char c = alanAdi.charAt(i);
            boolean izinli = (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '-' || c == '.';
            if (!izinli) {
                return "Alan adı yalnızca harf, rakam, nokta ve tire içerebilir: '" + c + "' kullanılamaz.";
            }
        }
        if (alanAdi.contains("..")) {
            return "E-postada art arda iki nokta olamaz.";
        }
        String[] etiketler = alanAdi.split("\\.", -1);
        if (etiketler.length < 2) {
            return "Alan adında en az bir nokta olmalı (ör. airbridge.com).";
        }
        for (String et : etiketler) {
            if (et.isEmpty()) {
                return "Alan adı nokta ile başlayamaz veya bitemez.";
            }
            if (et.length() > 63) {
                return "Alan adının her bölümü en fazla 63 karakter olabilir.";
            }
            if (et.startsWith("-") || et.endsWith("-")) {
                return "Alan adı bölümleri tire ile başlayamaz veya bitemez.";
            }
        }
        String tld = etiketler[etiketler.length - 1];
        if (tld.length() < 2 || !yalnizcaHarf(tld)) {
            return "Alan adının son bölümü en az 2 harften oluşmalı (ör. .com, .tr).";
        }
        return null;
    }

    // Sadece karakter kurali; arayuzdeki "gecersiz karakter yok" maddesi de bunu kullanir
    public static String sifreKarakterHatasi(String sifre) {
        String s = nfc(sifre);
        for (int i = 0; i < s.length(); ) {
            int cp = s.codePointAt(i);
            i += Character.charCount(cp);
            if (cp >= '!' && cp <= '~') {
                continue; // bosluk haric tum yazdirilabilir ASCII: harf, rakam ve klavye isaretleri
            }
            if (latinHarf(cp)) {
                continue; // ç, ş, é gibi Latin harfleri
            }
            if (Character.isISOControl(cp) || Character.getType(cp) == Character.FORMAT) {
                return "Şifre geçersiz bir kontrol karakteri içeriyor.";
            }
            if (Character.isWhitespace(cp) || Character.isSpaceChar(cp)) {
                return "Şifre boşluk içeremez.";
            }
            if (Character.isLetter(cp)) {
                return "Şifre yalnız Latin harfleri içerebilir: '" + karakter(cp) + "' (" + kod(cp)
                        + ") kullanılamaz.";
            }
            if (!Character.isBmpCodePoint(cp)) {
                return "Şifre emoji veya özel simge içeremez: '" + karakter(cp) + "'.";
            }
            return "Şifre geçersiz karakter içeriyor: '" + karakter(cp)
                    + "'. İzin verilenler: Latin harfleri, rakamlar ve " + SIFRE_OZEL_LISTE;
        }
        return null;
    }

    public static String sifreHatasi(String girilen, String eposta, String adSoyad) {
        if (girilen == null || girilen.isEmpty()) {
            return "Şifre boş bırakılamaz.";
        }
        String sifre = nfc(girilen); // dogrulama ve hash ayni (NFC) metin uzerinden
        String hata = sifreKarakterHatasi(sifre);
        if (hata != null) {
            return hata;
        }
        int uzunluk = sifre.codePointCount(0, sifre.length());
        if (uzunluk < SIFRE_EN_AZ) {
            return "Şifre en az " + SIFRE_EN_AZ + " karakter olmalı (şu an " + uzunluk + ").";
        }
        if (uzunluk > SIFRE_MAX) {
            return "Şifre en fazla " + SIFRE_MAX + " karakter olabilir (şu an " + uzunluk + ").";
        }
        if (!buyukHarfVar(sifre)) return "Şifre en az bir büyük harf içermeli.";
        if (!kucukHarfVar(sifre)) return "Şifre en az bir küçük harf içermeli.";
        if (!rakamVar(sifre)) return "Şifre en az bir rakam içermeli.";
        if (yayginMi(sifre)) {
            return "Bu şifre çok yaygın ve kolay tahmin edilir; başka bir şifre seçin.";
        }
        return kisiselBilgiHatasi(kucuk(sifre), eposta, adSoyad);
    }

    private static String kisiselBilgiHatasi(String kucukSifre, String eposta, String adSoyad) {
        String e = epostaNormallestir(eposta);
        int at = e.indexOf('@');
        String yerel = at > 0 ? e.substring(0, at) : "";
        // 1-2 harflik kullanici adi her sifrede gecer, anlamsiz bir yasak olurdu
        if (yerel.length() >= 3 && kucukSifre.contains(kucuk(yerel))) {
            return "Şifre e-posta adresinizin kullanıcı adını içermemeli.";
        }
        for (String parca : adNormallestir(adSoyad).split(" ")) {
            if (parca.codePointCount(0, parca.length()) >= 4 && kucukSifre.contains(kucuk(parca))) {
                return "Şifre adınızı veya soyadınızı içermemeli.";
            }
        }
        return null;
    }

    public static String tekrarHatasi(String sifre, String sifreTekrar) {
        if (sifreTekrar == null || sifreTekrar.isEmpty()) {
            return "Şifre tekrarı boş bırakılamaz.";
        }
        if (!nfc(sifreTekrar).equals(nfc(sifre))) {
            return "Şifreler eşleşmiyor.";
        }
        return null;
    }

    // 0 zayif, 1 orta, 2 guclu. Zorunlu kurallardan biri bozuksa hep 0: gosterge kurallarla celismesin.
    public static int sifreGucu(String girilen) {
        String sifre = nfc(girilen);
        int uzunluk = sifre.codePointCount(0, sifre.length());
        boolean kuralBozuk = uzunluk < SIFRE_EN_AZ || uzunluk > SIFRE_MAX || sifreKarakterHatasi(sifre) != null
                || !buyukHarfVar(sifre) || !kucukHarfVar(sifre) || !rakamVar(sifre) || yayginMi(sifre);
        if (kuralBozuk) {
            return 0;
        }
        return uzunluk >= 12 && ozelVar(sifre) ? 2 : 1;
    }

    // Arayuzdeki gosterge icin: ad/e-posta kurali dahil sifre gecersizse Zayif
    public static int sifreGucu(String sifre, String eposta, String adSoyad) {
        return sifreHatasi(sifre, eposta, adSoyad) != null ? 0 : sifreGucu(sifre);
    }

    public static boolean buyukHarfVar(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (Character.isUpperCase(s.charAt(i))) return true;
        }
        return false;
    }

    public static boolean kucukHarfVar(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (Character.isLowerCase(s.charAt(i))) return true;
        }
        return false;
    }

    public static boolean rakamVar(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') return true;
        }
        return false;
    }

    private static boolean ozelVar(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (SIFRE_OZEL.indexOf(s.charAt(i)) >= 0) return true;
        }
        return false;
    }

    private static boolean yayginMi(String sifre) {
        String k = kucuk(sifre);
        for (String y : YAYGIN_SIFRELER) {
            if (y.equals(k)) return true;
        }
        return false;
    }

    // ---------- dosya ----------

    // Ayni klasorde ikinci bir pencere dosyayi degistirmis olabilir: her islemden once yeniden okunur.
    // Dosya okunamadiysa false (o zaman hicbir sey yazilmaz).
    private boolean dosyayiTazele() {
        if (!dosyaOkunamadi) {
            yukle();
        }
        return !dosyaOkunamadi;
    }

    private void yukle() {
        DinamikDizi<Hesap> yeniHesaplar = new DinamikDizi<>();
        DinamikDizi<String> yeniBozuklar = new DinamikDizi<>();
        if (!Files.exists(dosya)) {
            hesaplar = yeniHesaplar; // ilk hesapta olusur
            bozukSatirlar = yeniBozuklar;
            return;
        }
        String icerik;
        try {
            icerik = Files.readString(dosya, StandardCharsets.UTF_8);
        } catch (IOException e) {
            // okunamayan dosyanin uzerine yazarsak kullanici hesaplari kaybolur
            dosyaOkunamadi = true;
            System.err.println("Hesap dosyasi okunamadi: " + dosya + " (" + e.getClass().getSimpleName() + ")");
            return;
        }
        if (icerik.startsWith("﻿")) {
            icerik = icerik.substring(1); // Not Defteri gibi editorler basa BOM ekleyebilir
        }
        for (String satir : icerik.split("\n")) {
            String temiz = satir.strip(); // Windows satir sonundaki \r de gider
            if (temiz.isEmpty()) {
                continue;
            }
            Hesap h = satirdanHesap(temiz);
            if (h != null && bul(yeniHesaplar, h.eposta) == null) {
                yeniHesaplar.ekle(h);
            } else {
                yeniBozuklar.ekle(temiz); // bozuk veya tekrar eden satir: silinmez, kayitta aynen geri yazilir
            }
        }
        hesaplar = yeniHesaplar;
        bozukSatirlar = yeniBozuklar;
    }

    // Bozuk, yarim ya da elle degistirilmis satirlar null doner (bozukSatirlar'da saklanir)
    private static Hesap satirdanHesap(String satir) {
        String[] p = satir.split(";", -1);
        // 6 alan: kurtarma kodu olmayan eski hesap; 8 alan: kurtarma kodlu. 7 alan bozuk sayilir.
        if ((p.length != 6 && p.length != 8) || !p[0].equals("HESAP")) {
            return null;
        }
        if (epostaHatasi(p[1]) != null || !p[1].equals(epostaNormallestir(p[1]))) {
            return null;
        }
        if (adHatasi(p[2]) != null) {
            return null;
        }
        int iterasyon;
        try {
            iterasyon = Integer.parseInt(p[3]);
        } catch (NumberFormatException e) {
            return null;
        }
        if (iterasyon < EN_AZ_ITERASYON || iterasyon > EN_COK_ITERASYON) {
            return null;
        }
        byte[] salt = hexOku(p[4]);
        byte[] hash = hexOku(p[5]);
        if (!ozetGecerli(salt, hash)) {
            return null;
        }
        Hesap h = new Hesap(p[1], p[2], iterasyon, salt, hash);
        if (p.length == 8) {
            h.kurtarmaSalt = hexOku(p[6]);
            h.kurtarmaHash = hexOku(p[7]);
            if (!ozetGecerli(h.kurtarmaSalt, h.kurtarmaHash)) {
                return null;
            }
        }
        return h;
    }

    private static boolean ozetGecerli(byte[] salt, byte[] hash) {
        return salt != null && salt.length == SALT_BAYT && hash != null && hash.length == HASH_BIT / 8;
    }

    private boolean kaydet() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < hesaplar.boyut(); i++) {
            Hesap h = hesaplar.getir(i);
            sb.append("HESAP;").append(h.eposta).append(';').append(h.adSoyad).append(';')
                    .append(h.iterasyon).append(';').append(hexYaz(h.salt)).append(';')
                    .append(hexYaz(h.hash));
            if (h.kurtarmaSalt != null) {
                sb.append(';').append(hexYaz(h.kurtarmaSalt)).append(';').append(hexYaz(h.kurtarmaHash));
            }
            sb.append('\n');
        }
        for (int i = 0; i < bozukSatirlar.boyut(); i++) {
            sb.append(bozukSatirlar.getir(i)).append('\n');
        }
        // once gecici dosyaya yaz, sonra tek hamlede degistir: yarim yazilmis dosya kalmasin
        Path gecici = dosya.resolveSibling(dosya.getFileName() + ".tmp");
        try {
            Files.writeString(gecici, sb.toString(), StandardCharsets.UTF_8);
            try {
                Files.move(gecici, dosya, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(gecici, dosya, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException e) {
            System.err.println("Hesap dosyasi yazilamadi: " + dosya + " (" + e.getMessage() + ")");
            try {
                Files.deleteIfExists(gecici);
            } catch (IOException silinemedi) {
                System.err.println("Gecici dosya silinemedi: " + gecici);
            }
            return false;
        }
    }

    private static Hesap bul(DinamikDizi<Hesap> liste, String normalEposta) {
        for (int i = 0; i < liste.boyut(); i++) {
            Hesap h = liste.getir(i);
            if (h.eposta.equals(normalEposta)) {
                return h;
            }
        }
        return null;
    }

    // ---------- yardimcilar ----------

    private static byte[] hashle(String sifre, byte[] salt, int iterasyon) {
        PBEKeySpec spec = new PBEKeySpec(sifre.toCharArray(), salt, iterasyon, HASH_BIT);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            // JDK'da her zaman bulunur; yoksa sifresiz devam etmek guvensiz olur
            throw new IllegalStateException("PBKDF2WithHmacSHA256 desteklenmiyor", e);
        } finally {
            spec.clearPassword();
        }
    }

    private static byte[] rastgeleBayt(int n) {
        byte[] b = new byte[n];
        RASTGELE.nextBytes(b);
        return b;
    }

    static String hexYaz(byte[] b) {
        StringBuilder sb = new StringBuilder(b.length * 2);
        for (byte x : b) {
            sb.append(HEX[(x >> 4) & 0xF]).append(HEX[x & 0xF]);
        }
        return sb.toString();
    }

    static byte[] hexOku(String s) {
        if (s.length() % 2 != 0) {
            return null;
        }
        byte[] b = new byte[s.length() / 2];
        for (int i = 0; i < b.length; i++) {
            int yuksek = Character.digit(s.charAt(2 * i), 16);
            int dusuk = Character.digit(s.charAt(2 * i + 1), 16);
            if (yuksek < 0 || dusuk < 0) {
                return null;
            }
            b[i] = (byte) ((yuksek << 4) | dusuk);
        }
        return b;
    }

    // Locale'e bagli toLowerCase Turkce sistemde "I"yi "ı" yapar; e-posta icin elle ASCII kucultme
    static String asciiKucuk(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            sb.append(c >= 'A' && c <= 'Z' ? (char) (c + 32) : c);
        }
        return sb.toString();
    }

    // macOS gibi sistemler "ş"yi "s + birlesik isaret" diye iki parca gonderebilir; tek bicime (NFC) getirilir
    static String nfc(String s) {
        return s == null ? "" : Normalizer.normalize(s, Normalizer.Form.NFC);
    }

    // Ad/sifre karsilastirmasi icin dilden bagimsiz kucultme ve katlama: I, ı, İ, i hepsi 'i' olur;
    // aksanlar atilir (ş -> s, é -> e) ki "Işıl" adi "ISIL" veya "Isil" sifresinde de yakalansin.
    // Yolcu aramasi da ayni katlamayi kullanir ("irem" -> "İrem"), bu yuzden public.
    public static String kucuk(String s) {
        String ayrik = Normalizer.normalize(s, Normalizer.Form.NFD);
        StringBuilder sb = new StringBuilder(ayrik.length());
        for (int i = 0; i < ayrik.length(); i++) {
            char c = ayrik.charAt(i);
            if (Character.getType(c) == Character.NON_SPACING_MARK) {
                continue; // NFD'de ayrilan aksan/cengel isareti
            }
            char k = Character.toLowerCase(c);
            sb.append(k == 'ı' ? 'i' : k);
        }
        return sb.toString();
    }

    // Turkce harfler de Latin yazisindadir; Hangul dolgu harfi (U+3164) gibi gorunmez/yabanci harfler elenir
    private static boolean latinHarf(int cp) {
        return Character.isLetter(cp) && Character.UnicodeScript.of(cp) == Character.UnicodeScript.LATIN;
    }

    // Gorunmeyen karakterler de mesajda anlasilsin diye kodu: U+3164
    private static String kod(int cp) {
        return String.format("U+%04X", cp);
    }

    private static boolean harfIcerir(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (Character.isLetter(s.charAt(i))) return true;
        }
        return false;
    }

    private static boolean yalnizcaHarf(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 'a' || c > 'z') return false;
        }
        return true;
    }

    private static String karakter(int cp) {
        return new String(Character.toChars(cp));
    }
}
