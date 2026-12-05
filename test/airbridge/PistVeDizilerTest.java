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

    public static void main(String[] args) throws java.io.IOException {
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
        kontrol("pistGetir siradaki pisti vermeli, sinir disinda null donmeli",
                yeniKule.pistGetir(0).pistNo == 1 && yeniKule.pistGetir(0).aktifUcusKodu.equals("TK1")
                && yeniKule.pistGetir(5) == null);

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

        // dosyaya kaydetme ve dosyadan yukleme (gecici dosya ile, gercek tanimlar.abg'ye dokunmaz)
        String yol = System.getProperty("java.io.tmpdir") + "/airbridge-test-tanimlar.abg";
        new java.io.File(yol).delete();

        PistVeDiziler kayitli = new PistVeDiziler(2);
        kayitli.dosyadanYukle(yol);
        kontrol("dosya yoksa olusturulmali ve pistler kalmali",
                new java.io.File(yol).exists() && kayitli.pistSayisi() == 2);
        kontrol("dosya yokken listeler bos baslamali", kayitli.getHavayollari().length == 0);

        kayitli.havayoluEkle("Corendon");
        kayitli.sehirEkle("TZX - Trabzon");
        kayitli.pistEkle();
        kayitli.pistiBakimaAl(1);
        kayitli.ucusaPistAta("TK77");
        kontrol("; iceren deger eklenmemeli", !kayitli.havayoluEkle("Bozuk;Deger"));

        PistVeDiziler yeniden = new PistVeDiziler(0);
        yeniden.dosyadanYukle(yol);
        kontrol("eklenen havayolu ve sehir dosyadan geri gelmeli",
                yeniden.getHavayollari().length == 1 && yeniden.getHavayollari()[0].equals("Corendon")
                && yeniden.getSehirler().length == 1 && yeniden.getSehirler()[0].equals("TZX - Trabzon"));
        kontrol("pist sayisi ve durumlari dosyadan geri gelmeli",
                yeniden.pistSayisi() == 3 && yeniden.bosPistBul() == 3 && yeniden.musaitPistSayisi() == 1);
        kontrol("yeni pist numarasi kaldigi yerden devam etmeli", yeniden.pistEkle() == 4);

        DosyaYoneticisi.dosyayiYenidenYaz(yol,
                "HAVAYOLU;AJet\nSACMA SATIR\nPIST;x;MUSAIT;YOK\nPIST;7;UCUYOR;YOK\nPIST;3;DOLU;TK9\n");
        PistVeDiziler bozuk = new PistVeDiziler(2);
        bozuk.dosyadanYukle(yol);
        kontrol("bozuk satirlar atlanmali, saglam olanlar okunmali",
                bozuk.getHavayollari().length == 1 && bozuk.pistSayisi() == 1
                && bozuk.bosPistBul() == -1 && bozuk.pistEkle() == 4);

        // ayni pist numarasi dosyada iki kez yazilmissa ilki gecerli olmali
        DosyaYoneticisi.dosyayiYenidenYaz(yol, "PIST;1;MUSAIT;YOK\nPIST;1;DOLU;TK9\nPIST;2;MUSAIT;YOK\n");
        PistVeDiziler tekrarli = new PistVeDiziler(0);
        tekrarli.dosyadanYukle(yol);
        kontrol("tekrar eden pist numarasi atlanmali",
                tekrarli.pistSayisi() == 2 && tekrarli.musaitPistSayisi() == 2);

        tekrarli.pistDurumuDegistir(1, false, "TK;1");
        PistVeDiziler noktali = new PistVeDiziler(0);
        noktali.dosyadanYukle(yol);
        kontrol("; iceren ucus kodu dosyadan ayni geri gelmeli",
                noktali.pistGetir(0).aktifUcusKodu.equals("TK;1"));

        noktali.pistDurumuDegistir(1, true, "YOK");
        noktali.pistSil(1);
        noktali.pistSil(2);
        PistVeDiziler pistsiz = new PistVeDiziler(4);
        pistsiz.dosyadanYukle(yol);
        kontrol("tum pistler silindiyse yeniden acilista geri gelmemeli", pistsiz.pistSayisi() == 0);
        kontrol("pistsiz kulede yeni pist 1 numarayi almali", pistsiz.pistEkle() == 1);

        // okunamayan (UTF-8 olmayan) dosya sonraki degisiklikte ezilmemeli
        byte[] bozukBaytlar = {'S', 'E', 'H', 'I', 'R', ';', (byte) 0xDD, '\n'};
        java.nio.file.Files.write(java.nio.file.Path.of(yol), bozukBaytlar);
        PistVeDiziler okunamayan = new PistVeDiziler(2);
        okunamayan.dosyadanYukle(yol);
        okunamayan.pistEkle();
        kontrol("okunamayan dosyanin uzerine yazilmamali",
                java.nio.file.Files.size(java.nio.file.Path.of(yol)) == bozukBaytlar.length);

        new java.io.File(yol).delete();

        System.out.println(hataSayisi == 0 ? "\nTum testler gecti." : "\nHata sayisi: " + hataSayisi);
    }
}
