package airbridge.datastructures;

import airbridge.model.KuyrukNode;

// Kalkis ve inis izni bekleyen ucuslari tutan kuyruk (ilk giren ilk cikar)
public class PistKuyrugu {
    private KuyrukNode bas;  // siradaki ilk ucus (front)
    private KuyrukNode son;  // siranin sonundaki ucus (rear)
    private int ucakSayisi;  // listeyi gezmeden sayiyi verebilmek icin tutulur

    public PistKuyrugu() {
        bas = null;
        son = null;
    }

    // ucagi siranin sonuna ekler
    public void sirayaEkle(String ucusKodu, String islemTipi) {
        KuyrukNode yeniUcus = new KuyrukNode(ucusKodu, islemTipi);
        ucakSayisi++;

        // kuyruk bossa ilk ucak hem bas hem son olur
        if (bas == null) {
            bas = yeniUcus;
            son = yeniUcus;
            return;
        }

        son.next = yeniUcus;
        son = yeniUcus;
    }

    // siranin basindaki ucagi cikarip dondurur, kuyruk bossa null
    public KuyrukNode siradanCikar() {
        if (bas == null) {
            return null;
        }

        KuyrukNode cikan = bas;
        bas = bas.next;

        // son ucak da cikinca kuyruk tamamen bosalir, son'u da sifirla
        if (bas == null) {
            son = null;
        }

        cikan.next = null;
        ucakSayisi--;
        return cikan;
    }

    // bekleyen tum ucuslari siralariyla ekrana yazdirir
    public void sirayiGoster() {
        if (bas == null) {
            System.out.println("Pist kuyrugunda bekleyen ucus yok.");
            return;
        }

        KuyrukNode gecici = bas;
        int sira = 1;
        while (gecici != null) {
            System.out.println(sira + ") " + gecici.ucusKodu + " | Islem: " + gecici.islemTipi);
            gecici = gecici.next;
            sira++;
        }
    }

    // siradaki ilk ucagi kuyruktan cikarmadan dondurur (peek), kuyruk bossa null
    public KuyrukNode siradakiUcus() {
        return bas;
    }

    public int ucakSayisi() {
        return ucakSayisi;
    }

    public boolean bosMu() {
        return bas == null;
    }

    // verilen kodlu ucak kuyrukta bekliyor mu
    public boolean kuyruktaMi(String ucusKodu) {
        KuyrukNode gecici = bas;
        while (gecici != null) {
            if (gecici.ucusKodu.equals(ucusKodu)) {
                return true;
            }
            gecici = gecici.next;
        }
        return false;
    }
}
