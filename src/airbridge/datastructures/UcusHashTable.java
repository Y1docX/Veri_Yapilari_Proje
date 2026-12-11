package airbridge.datastructures;

import airbridge.model.HashNode;
import airbridge.model.UcusNode;

// Ucuslari ucus koduna gore hizli aramak icin hash tablosu (Separate Chaining)
public class UcusHashTable {
    private static final int BASLANGIC_KOVA_SAYISI = 8;
    private static final double DOLULUK_SINIRI = 0.75;

    private HashNode[] kovalar;  // her kova bir bagli listenin basi
    private int kovaSayisi;
    private int ucusSayisi;      // tablodaki toplam ucus sayisi

    public UcusHashTable() {
        this(BASLANGIC_KOVA_SAYISI);
    }

    public UcusHashTable(int kovaSayisi) {
        // 0 kova olursa mod sifira bolunur, en az 1 kova olsun
        if (kovaSayisi < 1) {
            kovaSayisi = 1;
        }
        this.kovaSayisi = kovaSayisi;
        kovalar = new HashNode[kovaSayisi];
    }

    public int ucusSayisi() {
        return ucusSayisi;
    }

    // kovadaki zinciri sirasiyla (yeni eklenen basta) kod dizisi olarak verir, sinir disiysa bos dizi.
    // Ekranin hash fonksiyonunu kopyalamadan gercek zinciri gosterebilmesi icin; tabloyu degistirmez.
    public String[] zincirKodlari(int kovaIndeksi) {
        if (kovaIndeksi < 0 || kovaIndeksi >= kovaSayisi) {
            return new String[0];
        }

        int uzunluk = 0;
        for (HashNode gecici = kovalar[kovaIndeksi]; gecici != null; gecici = gecici.next) {
            uzunluk++;
        }

        String[] kodlar = new String[uzunluk];
        int i = 0;
        for (HashNode gecici = kovalar[kovaIndeksi]; gecici != null; gecici = gecici.next) {
            kodlar[i] = gecici.ucusKodu;
            i++;
        }
        return kodlar;
    }

    public int kovaSayisi() {
        return kovaSayisi;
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
        if (ucus == null || ucus.ucusKodu == null) {
            return;
        }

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

        if (ucusSayisi > kovaSayisi * DOLULUK_SINIRI) {
            yenidenBoyutlandir();
        }
    }

    // zincirler uzarsa arama O(n)'e kayar, o yuzden kova sayisini 2 katina cikarip dagitiriz
    private void yenidenBoyutlandir() {
        HashNode[] eskiKovalar = kovalar;

        kovaSayisi = kovaSayisi * 2;
        kovalar = new HashNode[kovaSayisi];

        for (int i = 0; i < eskiKovalar.length; i++) {
            HashNode gecici = eskiKovalar[i];
            while (gecici != null) {
                // baglantiyi bozmadan once sonrakini sakla
                HashNode sonraki = gecici.next;
                int kova = hashHesapla(gecici.ucusKodu);
                gecici.next = kovalar[kova];
                kovalar[kova] = gecici;
                gecici = sonraki;
            }
        }
    }

    // ucus koduna gore ucusu bulur, yoksa null
    public UcusNode ara(String ucusKodu) {
        if (ucusKodu == null) {
            return null;
        }

        HashNode gecici = kovalar[hashHesapla(ucusKodu)];

        while (gecici != null) {
            if (gecici.ucusKodu.equals(ucusKodu)) {
                return gecici.ucus;
            }
            gecici = gecici.next;
        }

        return null;
    }

    // ucus koduna gore ucusu tablodan siler, bulunamazsa false
    public boolean sil(String ucusKodu) {
        if (ucusKodu == null) {
            return false;
        }

        int kova = hashHesapla(ucusKodu);
        HashNode onceki = null;
        HashNode gecici = kovalar[kova];

        while (gecici != null) {
            if (gecici.ucusKodu.equals(ucusKodu)) {
                // zincirin basindaysa kova basini ilerlet, ortadaysa onceki dugum atlasin
                if (onceki == null) {
                    kovalar[kova] = gecici.next;
                } else {
                    onceki.next = gecici.next;
                }
                ucusSayisi--;
                return true;
            }
            onceki = gecici;
            gecici = gecici.next;
        }

        return false;
    }
}
