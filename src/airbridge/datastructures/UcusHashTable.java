package airbridge.datastructures;

import airbridge.model.HashNode;
import airbridge.model.UcusNode;

// Ucuslari ucus koduna gore hizli aramak icin hash tablosu (Separate Chaining)
public class UcusHashTable {
    private HashNode[] kovalar;  // her kova bir bagli listenin basi
    private int kovaSayisi;
    private int ucusSayisi;      // tablodaki toplam ucus sayisi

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

    // ucusu kendi kovasina ekler, ayni kodlu ucus varsa onu gunceller
    public void ekle(UcusNode ucus) {
        int kova = hashHesapla(ucus.ucusKodu);

        HashNode gecici = kovalar[kova];
        while (gecici != null) {
            if (gecici.ucusKodu.equals(ucus.ucusKodu)) {
                gecici.ucus = ucus;
                return;
            }
            gecici = gecici.next;
        }

        // yeni dugumu zincirin basina ekle, sonuna kadar gezmeye gerek kalmaz
        HashNode yeniDugum = new HashNode(ucus.ucusKodu, ucus);
        yeniDugum.next = kovalar[kova];
        kovalar[kova] = yeniDugum;
        ucusSayisi++;
    }

    // ucus koduna gore ucusu bulur, yoksa null
    public UcusNode ara(String ucusKodu) {
        HashNode gecici = kovalar[hashHesapla(ucusKodu)];

        while (gecici != null) {
            if (gecici.ucusKodu.equals(ucusKodu)) {
                return gecici.ucus;
            }
            gecici = gecici.next;
        }

        return null;
    }
}
