package airbridge.model;

// Hash tablosundaki bir kovada zincirleme tutulan dugum
public class HashNode {
    public String ucusKodu;   // anahtar
    public UcusNode ucus;     // anahtarin ucus bilgisi
    public HashNode next;     // ayni kovadaki sonraki dugum

    public HashNode(String ucusKodu, UcusNode ucus) {
        this.ucusKodu = ucusKodu;
        this.ucus = ucus;
        this.next = null; // yeni dugum henuz zincire baglanmadi
    }
}
