package airbridge.model;

// Kayitli bir kullanici hesabi. Sifre burada asla duz metin tutulmaz, sadece salt + hash.
public class Hesap {
    public String eposta;     // normallestirilmis (kucuk harfli) e-posta, hesabin anahtari
    public String adSoyad;
    public int iterasyon;     // PBKDF2 tekrar sayisi (ileride artirilirsa eski hesaplar bozulmasin diye saklanir)
    public byte[] salt;
    public byte[] hash;
    // kurtarma kodunun ozeti; ikisi de null ise hesap kurtarma kodu olmadan (eski bicimde) acilmis
    public byte[] kurtarmaSalt;
    public byte[] kurtarmaHash;

    public Hesap(String eposta, String adSoyad, int iterasyon, byte[] salt, byte[] hash) {
        this.eposta = eposta;
        this.adSoyad = adSoyad;
        this.iterasyon = iterasyon;
        this.salt = salt;
        this.hash = hash;
    }
}
