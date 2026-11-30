package airbridge;

import airbridge.datastructures.PistKuyrugu;
import airbridge.datastructures.PistVeDiziler;

// Pist islemlerini elle kontrol eden basit test (kutuphane kullanmadan)
// Calistirma: javac -d out -sourcepath src test/airbridge/PistVeDizilerTest.java && java -cp out airbridge.PistVeDizilerTest
public class PistVeDizilerTest {
    static int hataSayisi = 0;

    static void kontrol(String ad, boolean sonuc) {
        System.out.println((sonuc ? "GECTI  " : "KALDI  ") + ad);
        if (!sonuc) {
            hataSayisi++;
        }
    }

    public static void main(String[] args) {
        PistVeDiziler kule = new PistVeDiziler(2);

        kontrol("ilk bos pist 1 numarali olmali", kule.bosPistBul() == 1);

        kontrol("ucus ilk bos piste atanmali", kule.ucusaPistAta("TK2026") == 1);
        kontrol("atanan pist artik bos sayilmamali", kule.bosPistBul() == 2);

        kontrol("ikinci ucus 2. piste atanmali", kule.ucusaPistAta("PC100") == 2);
        kontrol("pist kalmayinca -1 donmeli", kule.ucusaPistAta("XQ300") == -1);

        kontrol("dolu pist musait yapilabilmeli", kule.pistDurumuDegistir(1, true, "YOK"));
        kontrol("bosalan pist tekrar bulunmali", kule.bosPistBul() == 1);

        kontrol("bakima alinan pist atanmamali", kule.pistiBakimaAl(1) && kule.bosPistBul() == -1);
        kontrol("bakimdaki pist dolu yapilamamali", !kule.pistDurumuDegistir(1, false, "TK1"));
        kontrol("olmayan pist icin false donmeli", !kule.pistDurumuDegistir(9, true, "YOK"));

        // dinamik pist ekleme / silme
        PistVeDiziler yeniKule = new PistVeDiziler(1);
        int eklenen = yeniKule.pistEkle();
        kontrol("pistEkle yeni numara vermeli", eklenen == 2 && yeniKule.pistSayisi() == 2);
        yeniKule.ucusaPistAta("TK1");
        kontrol("dolu pist silinememeli", !yeniKule.pistSil(1));
        kontrol("musait pist silinebilmeli", yeniKule.pistSil(2) && yeniKule.pistSayisi() == 1);
        kontrol("olmayan pist silinememeli", !yeniKule.pistSil(2));
        kontrol("silinen numara tekrar verilmemeli", yeniKule.pistEkle() == 3);
        kontrol("musaitPistSayisi dogru olmali", yeniKule.musaitPistSayisi() == 1);

        PistVeDiziler buyuk = new PistVeDiziler(0);
        for (int i = 0; i < 20; i++) {
            buyuk.pistEkle();
        }
        boolean hepsiVar = buyuk.pistSayisi() == 20;
        for (int no = 1; no <= 20; no++) {
            hepsiVar = hepsiVar && buyuk.pistDurumuDegistir(no, true, "YOK");
        }
        kontrol("kapasiteyi asan pistlerin hepsi bulunmali", hepsiVar && buyuk.bosPistBul() == 1);

        // havayolu ekleme
        int onceki = kule.getHavayollari().length;
        kontrol("yeni havayolu eklenmeli", kule.havayoluEkle("Corendon"));
        kontrol("tekrar eden havayolu eklenmemeli", !kule.havayoluEkle("Corendon"));
        kontrol("bos havayolu eklenmemeli", !kule.havayoluEkle("   ") && !kule.havayoluEkle(null));
        kontrol("havayolu sayisi 1 artmali", kule.getHavayollari().length == onceki + 1);
        kontrol("sehir/ucakId/saat eklenebilmeli", kule.sehirEkle("ASR - Kayseri")
                && kule.ucakIdEkle("TC-XYZ") && kule.saatEkle("03:00") && !kule.saatEkle("03:00"));

        // kuyruktaki ucaga pist verme
        PistVeDiziler kule2 = new PistVeDiziler(1);
        PistKuyrugu kuyruk = new PistKuyrugu();
        kontrol("bos kuyrukta -1 donmeli", kule2.siradakineIzinVer(kuyruk) == -1);
        kuyruk.sirayaEkle("TK10", "Kalkis");
        kuyruk.sirayaEkle("PC20", "Inis");
        kontrol("siradaki ucak bos pist almali", kule2.siradakineIzinVer(kuyruk) == 1
                && kuyruk.siradakiUcus().ucusKodu.equals("PC20"));
        kontrol("pist yokken -1 donmeli ve ucak kuyrukta kalmali", kule2.siradakineIzinVer(kuyruk) == -1
                && kuyruk.siradakiUcus().ucusKodu.equals("PC20"));

        System.out.println(hataSayisi == 0 ? "\nTum testler gecti." : "\nHata sayisi: " + hataSayisi);
    }
}
