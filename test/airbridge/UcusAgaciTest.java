package airbridge;

import airbridge.datastructures.UcusAgaci;
import airbridge.model.UcusNode;

// Kalkis zamanina gore BST'yi elle kontrol eden basit test (kutuphane yok, dosyaya hic yazmaz)
public class UcusAgaciTest {
    static int toplam = 0;
    static int gecen = 0;

    static void kontrol(String ad, boolean sonuc) {
        toplam++;
        if (sonuc) {
            gecen++;
        }
        System.out.println((sonuc ? "GECTI  " : "KALDI  ") + ad);
    }

    static UcusNode ucus(String kod, String tarih, String saat) {
        return new UcusNode(kod, "TC-ABC", "THY", "IST - Istanbul", "ESB - Ankara", tarih, saat, "23:59");
    }

    // in-order sonucunu "A,B,C" seklinde verir
    static String kodSirasi(UcusAgaci agac) {
        StringBuilder sb = new StringBuilder();
        UcusNode[] dizi = agac.siraliDizi();
        for (int i = 0; i < dizi.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(dizi[i].ucusKodu);
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        UcusAgaci bos = new UcusAgaci();
        kontrol("bos agacta dizi bos", bos.siraliDizi().length == 0 && bos.dugumSayisi() == 0);

        // metin karsilastirmasinda "9:30" > "10:00" olurdu; anahtar sayisal olmali
        UcusAgaci agac = new UcusAgaci();
        agac.ekle(ucus("B", "08.12.2026", "10:00"));
        agac.ekle(ucus("A", "08.12.2026", "9:30"));
        kontrol("9:30, 10:00'dan once", kodSirasi(agac).equals("A,B"));

        // tarih saatten once gelir
        agac = new UcusAgaci();
        agac.ekle(ucus("GEC", "02.01.2027", "09:00"));
        agac.ekle(ucus("ERKEN", "01.01.2027", "10:00"));
        agac.ekle(ucus("YIL", "31.12.2026", "23:00"));
        kontrol("tarih onceligi", kodSirasi(agac).equals("YIL,ERKEN,GEC"));

        // esit anahtarda ekleme sirasi korunur
        agac = new UcusAgaci();
        agac.ekle(ucus("E1", "08.12.2026", "12:00"));
        agac.ekle(ucus("E2", "08.12.2026", "12:00"));
        agac.ekle(ucus("E0", "08.12.2026", "11:00"));
        agac.ekle(ucus("E3", "08.12.2026", "12:00"));
        kontrol("esit anahtarda ekleme sirasi", kodSirasi(agac).equals("E0,E1,E2,E3"));

        // bos/null/bozuk saat ve tarih sona gider, istisna yok
        agac = new UcusAgaci();
        boolean istisnaYok = true;
        try {
            agac.ekle(ucus("NULLSAAT", "08.12.2026", null));
            agac.ekle(ucus("ILK", "08.12.2026", "06:00"));
            agac.ekle(ucus("BOS", "08.12.2026", ""));
            agac.ekle(ucus("BOZUK", "08.12.2026", "25:99"));
            agac.ekle(ucus("NULLTARIH", null, "05:00"));
            agac.ekle(ucus("SON", "09.12.2026", "07:00"));
            agac.ekle(null);
            agac.saateGoreSirala();
        } catch (RuntimeException e) {
            istisnaYok = false;
        }
        kontrol("bozuk veride istisna yok", istisnaYok);
        kontrol("bozuk kayitlar sonda, ekleme sirasiyla",
                kodSirasi(agac).equals("ILK,SON,NULLSAAT,BOS,BOZUK,NULLTARIH"));
        kontrol("ekle(null) yok sayilir", agac.dugumSayisi() == 6 && agac.siraliDizi().length == 6);

        // getKok degismedi: ilk eklenen kok olur
        kontrol("getKok ilk eklenen", agac.getKok() != null && agac.getKok().ucus.ucusKodu.equals("NULLSAAT"));

        int kalan = toplam - gecen;
        System.out.println("Toplam: " + toplam + ", gecen: " + gecen + ", kalan: " + kalan);
        if (kalan > 0) {
            System.exit(1);
        }
    }
}
