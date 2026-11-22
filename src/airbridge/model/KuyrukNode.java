package airbridge.model;

// Pist kuyrugunda bekleyen her bir ucak icin dugum
public class KuyrukNode {
    public String ucusKodu;    // bekleyen ucusun kodu
    public String islemTipi;   // "KALKIS" veya "INIS"
    public KuyrukNode next;    // siradaki ucus

    public KuyrukNode(String ucusKodu, String islemTipi) {
        this.ucusKodu = ucusKodu;
        this.islemTipi = islemTipi;
        this.next = null; // yeni dugum henuz siraya baglanmadi
    }
}
