package airbridge.model;

// Yolcu bagli listesindeki her bir dugum (tek yonlu)
public class YolcuNode {
    public String tcNo;       // TC kimlik no veya pasaport no
    public String adSoyad;
    public String biletNo;
    public String koltukNo;
    public String ucusKodu;   // yolcunun bagli oldugu ucusun kodu
    public YolcuNode next;    // listedeki bir sonraki yolcu

    public YolcuNode(String tcNo, String adSoyad, String biletNo, String koltukNo, String ucusKodu) {
        this.tcNo = tcNo;
        this.adSoyad = adSoyad;
        this.biletNo = biletNo;
        this.koltukNo = koltukNo;
        this.ucusKodu = ucusKodu;
        this.next = null; // yeni dugum olusturuldugunda henuz kimseye baglanmadi
    }

    // Aranan deger bu yolcunun TC/pasaport no'su veya bilet no'su mu
    public boolean kimligiEslesir(String aranan) {
        return tcNo.equals(aranan) || biletNo.equals(aranan);
    }
}
