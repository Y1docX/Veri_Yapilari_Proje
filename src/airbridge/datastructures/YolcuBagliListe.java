package airbridge.datastructures;

import airbridge.DosyaYoneticisi;
import airbridge.model.YolcuNode;

// Bir ucusa ait yolculari tutan tek yonlu bagli liste
public class YolcuBagliListe {
    private YolcuNode head;

    public YolcuBagliListe() {
        this.head = null;
    }

    // Yeni yolcuyu listenin sonuna ekler ve yolcular.abg dosyasina kaydeder,
    // koltuk doluysa eklemez ve false doner
    public boolean yolcuEkle(String tcNo, String adSoyad, String biletNo, String koltukNo, String ucusKodu) {
        if (koltukDoluMu(koltukNo)) {
            return false;
        }

        YolcuNode yeniYolcu = new YolcuNode(tcNo, adSoyad, biletNo, koltukNo, ucusKodu);
        sonaEkle(yeniYolcu);
        DosyaYoneticisi.yolcuyuDosyayaEkle(yeniYolcu);
        return true;
    }

    // Program acilisinda yolcular.abg'den okunan yolcuyu listeye ekler,
    // kayit zaten dosyada oldugu icin tekrar dosyaya yazmaz
    public boolean dosyadanYolcuEkle(String tcNo, String adSoyad, String biletNo, String koltukNo, String ucusKodu) {
        if (koltukDoluMu(koltukNo)) {
            return false;
        }

        sonaEkle(new YolcuNode(tcNo, adSoyad, biletNo, koltukNo, ucusKodu));
        return true;
    }

    // Dugumu listenin sonuna baglar (dosyaya yazmaz)
    private void sonaEkle(YolcuNode yeniYolcu) {
        // liste bossa ilk yolcu head
        if (head == null) {
            head = yeniYolcu;
            return;
        }

        // son dugume  git
        YolcuNode gecici = head;
        while (gecici.next != null) {
            gecici = gecici.next;
        }
        gecici.next = yeniYolcu;
    }

    // Verilen koltukta bu ucusta oturan bir yolcu var mi kontrol eder
    public boolean koltukDoluMu(String koltukNo) {
        YolcuNode gecici = head;
        while (gecici != null) {
            if (gecici.koltukNo.equalsIgnoreCase(koltukNo)) {
                return true;
            }
            gecici = gecici.next;
        }
        return false;
    }

    // TC/pasaport no veya bilet no ile yolcuyu bulup listeden koparir
    public boolean yolcuSil(String aranan) {
        if (head == null) {
            return false;
        }

        // silinecek yolcu head ise head'i bir sonrakine kaydir
        if (head.tcNo.equals(aranan) || head.biletNo.equals(aranan)) {
            YolcuNode silinen = head;
            head = head.next;
            DosyaYoneticisi.yolcuyuDosyadanSil(silinen);
            return true;
        }

        // bir onceki dugumu tutarak ilerle ki baglantiyi atlatabilelim
        YolcuNode onceki = head;
        while (onceki.next != null) {
            YolcuNode simdiki = onceki.next;
            if (simdiki.tcNo.equals(aranan) || simdiki.biletNo.equals(aranan)) {
                onceki.next = simdiki.next;
                DosyaYoneticisi.yolcuyuDosyadanSil(simdiki);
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

    // Ucustaki toplam yolcu sayisini listeyi gezerek hesaplar
    public int yolcuSayisi() {
        int sayac = 0;
        YolcuNode gecici = head;
        while (gecici != null) {
            sayac++;
            gecici = gecici.next;
        }
        return sayac;
    }

    // Arayuzde (JTable) yolculari gezebilmek icin listenin basini verir
    public YolcuNode getHead() {
        return head;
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
