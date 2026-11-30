package airbridge;

import airbridge.datastructures.PistKuyrugu;
import airbridge.model.KuyrukNode;

// Pist kuyrugunu elle kontrol eden basit test (kutuphane kullanmadan)
// Calistirma: javac -d out -sourcepath src test/airbridge/PistKuyruguTest.java && java -cp out airbridge.PistKuyruguTest
public class PistKuyruguTest {
    static int hataSayisi = 0;

    static void kontrol(String ad, boolean sonuc) {
        System.out.println((sonuc ? "GECTI  " : "KALDI  ") + ad);
        if (!sonuc) {
            hataSayisi++;
        }
    }

    public static void main(String[] args) {
        PistKuyrugu kuyruk = new PistKuyrugu();

        kontrol("bos kuyruk bosMu true olmali", kuyruk.bosMu());
        kontrol("bos kuyrukta ucak sayisi 0 olmali", kuyruk.ucakSayisi() == 0);
        kontrol("bos kuyruktan cikarinca null donmeli", kuyruk.siradanCikar() == null);
        kontrol("bos kuyrukta siradakiUcus null olmali", kuyruk.siradakiUcus() == null);
        kontrol("bos kuyrukta kuyruktaMi false olmali", !kuyruk.kuyruktaMi("TK1"));

        kuyruk.sirayaEkle("TK1", "KALKIS");
        kuyruk.sirayaEkle("TK2", "INIS");
        kuyruk.sirayaEkle("TK3", "KALKIS");

        kontrol("ekleyince bosMu false olmali", !kuyruk.bosMu());
        kontrol("3 ekleyince sayac 3 olmali", kuyruk.ucakSayisi() == 3);
        kontrol("siradakiUcus ilk eklenen olmali", kuyruk.siradakiUcus().ucusKodu.equals("TK1"));
        kontrol("siradakiUcus cikarmamali", kuyruk.ucakSayisi() == 3 && kuyruk.siradakiUcus().ucusKodu.equals("TK1"));

        kontrol("kuyruktaki ucak bulunmali", kuyruk.kuyruktaMi("TK2"));
        kontrol("kuyrukta olmayan ucak bulunmamali", !kuyruk.kuyruktaMi("XX9"));

        KuyrukNode ilk = kuyruk.siradanCikar();
        kontrol("ilk giren ilk cikmali", ilk.ucusKodu.equals("TK1") && ilk.islemTipi.equals("KALKIS"));
        kontrol("cikarinca sayac azalmali", kuyruk.ucakSayisi() == 2);
        kontrol("cikan ucak artik kuyrukta olmamali", !kuyruk.kuyruktaMi("TK1"));

        kontrol("ikinci sirada TK2 cikmali", kuyruk.siradanCikar().ucusKodu.equals("TK2"));
        kontrol("ucuncu sirada TK3 cikmali", kuyruk.siradanCikar().ucusKodu.equals("TK3"));
        kontrol("tamamen bosalinca bosMu true olmali", kuyruk.bosMu());
        kontrol("tamamen bosalinca sayac 0 olmali", kuyruk.ucakSayisi() == 0);
        kontrol("bosalinca fazladan cikarma sayaci bozmamali", kuyruk.siradanCikar() == null && kuyruk.ucakSayisi() == 0);

        // son = null hatasini yakalar: bosalan kuyruga tekrar ekleme
        kuyruk.sirayaEkle("TK4", "INIS");
        kuyruk.sirayaEkle("TK5", "KALKIS");
        kontrol("bosalan kuyruga tekrar eklenince sayac 2 olmali", kuyruk.ucakSayisi() == 2);
        kontrol("tekrar eklemede ilk ucak TK4 olmali", kuyruk.siradanCikar().ucusKodu.equals("TK4"));
        kontrol("tekrar eklemede ikinci ucak TK5 olmali", kuyruk.siradanCikar().ucusKodu.equals("TK5"));
        kontrol("sonunda kuyruk bos olmali", kuyruk.bosMu() && kuyruk.ucakSayisi() == 0);

        System.out.println(hataSayisi == 0 ? "\nTum testler gecti." : "\nHata sayisi: " + hataSayisi);
    }
}
