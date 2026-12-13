package airbridge.datastructures;

import airbridge.UcusKurallari;
import airbridge.model.AgacNode;
import airbridge.model.UcusNode;

// Ucuslari kalkis zamanina (tarih + saat) gore tutan ikili arama agaci
public class UcusAgaci {

    private AgacNode kok;
    private int dugumSayisi;

    public UcusAgaci() {
        kok = null;
        dugumSayisi = 0;
    }

    // Kucuk anahtar sola, esit veya buyuk saga: esit anahtarda ekleme sirasi korunur
    public void ekle(UcusNode ucus) {
        if (ucus == null) {
            return;
        }
        AgacNode yeni = new AgacNode(ucus);
        dugumSayisi++;

        if (kok == null) {
            kok = yeni;
            return;
        }

        // metin karsilastirmasi "9:30" > "10:00" der; sayisal anahtar kullaniyoruz
        long anahtar = UcusKurallari.zamanAnahtari(ucus.tarih, ucus.kalkisSaati);
        AgacNode gecici = kok;

        while (true) {
            long geciciAnahtar = UcusKurallari.zamanAnahtari(gecici.ucus.tarih, gecici.ucus.kalkisSaati);
            if (anahtar < geciciAnahtar) {
                if (gecici.sol == null) {
                    gecici.sol = yeni;
                    return;
                }
                gecici = gecici.sol;
            } else {
                if (gecici.sag == null) {
                    gecici.sag = yeni;
                    return;
                }
                gecici = gecici.sag;
            }
        }
    }

    public void saateGoreSirala() {
        inorder(kok);
    }

    private void inorder(AgacNode dugum) {
        if (dugum == null) {
            return;
        }
        inorder(dugum.sol);
        System.out.println(dugum.ucus.ucusKodu + " - " + dugum.ucus.tarih + " " + dugum.ucus.kalkisSaati);
        inorder(dugum.sag);
    }

    // Agacin in-order (zamana gore sirali) hali
    public UcusNode[] siraliDizi() {
        UcusNode[] dizi = new UcusNode[dugumSayisi];
        diziyeDoldur(kok, dizi, 0);
        return dizi;
    }

    // Dugumu dizinin "sira" konumundan itibaren yerlestirir, sonraki bos konumu dondurur
    private int diziyeDoldur(AgacNode dugum, UcusNode[] dizi, int sira) {
        if (dugum == null) {
            return sira;
        }
        sira = diziyeDoldur(dugum.sol, dizi, sira);
        dizi[sira] = dugum.ucus;
        sira++;
        return diziyeDoldur(dugum.sag, dizi, sira);
    }

    public int dugumSayisi() {
        return dugumSayisi;
    }

    public AgacNode getKok() {
        return kok;
    }
}
