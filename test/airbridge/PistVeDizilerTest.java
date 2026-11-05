package airbridge;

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

        System.out.println(hataSayisi == 0 ? "\nTum testler gecti." : "\nHata sayisi: " + hataSayisi);
    }
}
