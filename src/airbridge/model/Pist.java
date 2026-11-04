package airbridge.model;

// Havalimanindaki tek bir pisti temsil eder
public class Pist {
    public int pistNo;
    public String pistKodu;       // ornek: Pist-1
    public boolean musaitMi;
    public boolean bakimda;
    public String aktifUcusKodu;  // pist doluysa uzerindeki ucusun kodu

    public Pist(int pistNo, String pistKodu) {
        this.pistNo = pistNo;
        this.pistKodu = pistKodu;
        this.musaitMi = true;     // yeni pist baslangicta bos
        this.bakimda = false;
        this.aktifUcusKodu = "YOK";
    }
}
