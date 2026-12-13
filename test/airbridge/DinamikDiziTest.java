package airbridge;

import airbridge.datastructures.DinamikDizi;

// DinamikDizi'yi elle kontrol eden basit test (kutuphane kullanmadan)
// Calistirma: javac -d out -sourcepath src test/airbridge/DinamikDiziTest.java && java -cp out airbridge.DinamikDiziTest
public class DinamikDiziTest {
    static int toplam = 0;
    static int hataSayisi = 0;

    static void kontrol(String ad, boolean sonuc) {
        toplam++;
        System.out.println((sonuc ? "GECTI  " : "KALDI  ") + ad);
        if (!sonuc) {
            hataSayisi++;
        }
    }

    public static void main(String[] args) {
        DinamikDizi<Integer> dizi = new DinamikDizi<>();
        kontrol("yeni dizi bos olmali", dizi.boyut() == 0);

        for (int i = 0; i < 12; i++) {
            dizi.ekle(i * 10);
        }
        kontrol("kapasite asilinca boyut 12 olmali", dizi.boyut() == 12);

        boolean sirali = true;
        for (int i = 0; i < 12; i++) {
            sirali = sirali && dizi.getir(i) == i * 10;
        }
        kontrol("buyumeden sonra elemanlar korunmali", sirali);

        kontrol("negatif indeks null donmeli", dizi.getir(-1) == null);
        kontrol("sinir disi indeks null donmeli", dizi.getir(12) == null);

        kontrol("sinir disi silme false donmeli", !dizi.sil(-1) && !dizi.sil(12));

        kontrol("bastan silinebilmeli", dizi.sil(0) && dizi.getir(0) == 10 && dizi.boyut() == 11);
        kontrol("ortadan silinebilmeli", dizi.sil(5) && dizi.getir(5) == 70 && dizi.boyut() == 10);
        kontrol("sondan silinebilmeli", dizi.sil(9) && dizi.getir(9) == null && dizi.boyut() == 9);

        dizi.ekle(999);
        kontrol("silmeden sonra ekleme calismali", dizi.getir(9) == 999 && dizi.boyut() == 10);

        System.out.println("\nToplam: " + toplam + ", gecen: " + (toplam - hataSayisi) + ", kalan: " + hataSayisi);
        System.out.println(hataSayisi == 0 ? "Tum testler gecti." : "Hata sayisi: " + hataSayisi);
        if (hataSayisi > 0) {
            System.exit(1);
        }
    }
}
