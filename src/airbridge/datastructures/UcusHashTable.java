package airbridge.datastructures;

import airbridge.model.HashNode;
import airbridge.model.UcusNode;

// Ucuslari ucus koduna gore hizli aramak icin hash tablosu (Separate Chaining)
public class UcusHashTable {
    private HashNode[] kovalar;  // her kova bir bagli listenin basi
    private int kovaSayisi;

    public UcusHashTable(int kovaSayisi) {
        this.kovaSayisi = kovaSayisi;
        kovalar = new HashNode[kovaSayisi];
    }

    // ucus kodunu 0 ile kovaSayisi-1 arasinda bir kova numarasina cevirir
    private int hashHesapla(String ucusKodu) {
        int toplam = 0;
        for (int i = 0; i < ucusKodu.length(); i++) {
            // her adimda mod aldigi icin tasma olmaz, sonuc negatif cikmaz
            toplam = (toplam * 31 + ucusKodu.charAt(i)) % kovaSayisi;
        }
        return toplam;
    }
}
