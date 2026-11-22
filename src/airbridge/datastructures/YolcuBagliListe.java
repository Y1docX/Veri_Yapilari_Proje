package airbridge.datastructures;

import airbridge.model.YolcuNode;

// Bir ucusa ait yolculari tutan tek yonlu bagli liste
public class YolcuBagliListe {
    private YolcuNode head;

    public YolcuBagliListe() {
        this.head = null;
    }

    // Yeni yolcuyu listenin sonuna ekler
    public void yolcuEkle(String tcNo, String adSoyad, String biletNo, String koltukNo, String ucusKodu) {
        YolcuNode yeniYolcu = new YolcuNode(tcNo, adSoyad, biletNo, koltukNo, ucusKodu);

        // liste bossa ilk yolcu head olur
        if (head == null) {
            head = yeniYolcu;
            return;
        }

        // son dugume kadar ilerle
        YolcuNode gecici = head;
        while (gecici.next != null) {
            gecici = gecici.next;
        }
        gecici.next = yeniYolcu;
    }

    // TC/pasaport no veya bilet no ile yolcuyu bulup listeden koparir
    public boolean yolcuSil(String aranan) {
        if (head == null) {
            return false;
        }

        // silinecek yolcu head ise head'i bir sonrakine kaydir
        if (head.tcNo.equals(aranan) || head.biletNo.equals(aranan)) {
            head = head.next;
            return true;
        }

        // bir onceki dugumu tutarak ilerle ki baglantiyi atlatabilelim
        YolcuNode onceki = head;
        while (onceki.next != null) {
            YolcuNode simdiki = onceki.next;
            if (simdiki.tcNo.equals(aranan) || simdiki.biletNo.equals(aranan)) {
                onceki.next = simdiki.next;
                return true;
            }
            onceki = simdiki;
        }

        return false; // yolcu bulunamadi
    }

    // TC/pasaport no veya bilet no ile yolcuyu bulur, yoksa null doner
    public YolcuNode yolcuAra(String aranan) {
        YolcuNode gecici = head;
        while (gecici != null) {
            if (gecici.tcNo.equals(aranan) || gecici.biletNo.equals(aranan)) {
                return gecici;
            }
            gecici = gecici.next;
        }
        return null;
    }

    // Ucustaki tum yolculari alt alta ekrana yazdirir
    public void yolculariGoster() {
        if (head == null) {
            System.out.println("Bu ucusa kayitli yolcu bulunmamaktadir.");
            return;
        }

        YolcuNode gecici = head;
        int sira = 1;
        while (gecici != null) {
            System.out.println(sira + ") " + gecici.adSoyad
                    + " | TC/Pasaport: " + gecici.tcNo
                    + " | Bilet: " + gecici.biletNo
                    + " | Koltuk: " + gecici.koltukNo
                    + " | Ucus: " + gecici.ucusKodu);
            gecici = gecici.next;
            sira++;
        }
    }
}
