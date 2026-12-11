package airbridge;

import airbridge.datastructures.UcusHashTable;
import airbridge.model.UcusNode;

// Hash tablosunu elle kontrol eden basit test (kutuphane kullanmadan)
// Calistirma: javac -d out -sourcepath src test/airbridge/UcusHashTableTest.java && java -cp out airbridge.UcusHashTableTest
public class UcusHashTableTest {
    static int toplam = 0;
    static int hataSayisi = 0;

    static void kontrol(String ad, boolean sonuc) {
        toplam++;
        System.out.println((sonuc ? "GECTI  " : "KALDI  ") + ad);
        if (!sonuc) {
            hataSayisi++;
        }
    }

    static UcusNode ucusOlustur(String kod) {
        return new UcusNode(kod, "TC-X", "THY", "IST", "ANK", "01.01.2026", "10:00", "11:00");
    }

    public static void main(String[] args) {
        UcusHashTable tablo = new UcusHashTable(2);
        UcusNode tk1 = ucusOlustur("TK1");
        tablo.ekle(tk1);

        kontrol("eklenen ucus bulunmali", tablo.ara("TK1") == tk1);
        kontrol("olmayan kod null donmeli", tablo.ara("YOK") == null);

        UcusNode tk1Yeni = ucusOlustur("TK1");
        tablo.ekle(tk1Yeni);
        kontrol("ayni kod tekrar eklenince guncellenmeli", tablo.ara("TK1") == tk1Yeni);
        kontrol("guncelleme ucus sayisini artirmamali", tablo.ucusSayisi() == 1);

        // cakisma: 1 kovali tabloda hepsi ayni zincire duser
        UcusHashTable tek = new UcusHashTable(0);
        kontrol("0 kova istenince 1 kova kurulmali", tek.kovaSayisi() == 1);
        UcusNode a = ucusOlustur("A");
        UcusNode b = ucusOlustur("B");
        UcusNode c = ucusOlustur("C");
        tek.ekle(a);
        tek.ekle(b);
        tek.ekle(c);
        kontrol("cakisan ucuslarin hepsi bulunmali",
                tek.ara("A") == a && tek.ara("B") == b && tek.ara("C") == c);

        // zincir sirasi: son eklenen basta (C -> B -> A); basi, ortayi, sonu sil
        kontrol("zincir basi silinmeli", tek.sil("C") && tek.ara("C") == null);
        kontrol("zincir basi silinince digerleri kalmali", tek.ara("A") == a && tek.ara("B") == b);

        tek.ekle(c); // yine C -> B -> A
        kontrol("zincir ortasi silinmeli", tek.sil("B") && tek.ara("B") == null);
        kontrol("zincir ortasi silinince digerleri kalmali", tek.ara("A") == a && tek.ara("C") == c);

        kontrol("zincir sonu silinmeli", tek.sil("A") && tek.ara("A") == null);
        kontrol("zincir sonu silinince diger kalmali", tek.ara("C") == c);
        kontrol("silmeler ucus sayisini dusurmeli", tek.ucusSayisi() == 1);

        kontrol("olmayan kod silinince false donmeli", !tek.sil("YOK"));
        kontrol("olmayan kod silmek sayiyi degistirmemeli", tek.ucusSayisi() == 1);
        kontrol("silinen ucus tekrar silinememeli", !tek.sil("A"));

        // dinamik buyume
        UcusHashTable buyuk = new UcusHashTable();
        int baslangicKova = buyuk.kovaSayisi();
        UcusNode[] ucuslar = new UcusNode[100];
        for (int i = 0; i < 100; i++) {
            ucuslar[i] = ucusOlustur("TK" + i);
            buyuk.ekle(ucuslar[i]);
        }
        kontrol("parametresiz constructor 8 kova ile baslamali", baslangicKova == 8);
        kontrol("cok ucus eklenince kova sayisi artmali", buyuk.kovaSayisi() > baslangicKova);
        kontrol("ucus sayisi 100 olmali", buyuk.ucusSayisi() == 100);

        boolean hepsiVar = true;
        for (int i = 0; i < 100; i++) {
            if (buyuk.ara("TK" + i) != ucuslar[i]) {
                hepsiVar = false;
            }
        }
        kontrol("buyumeden sonra 100 ucusun hepsi bulunmali", hepsiVar);

        // null guvenligi
        UcusHashTable bos = new UcusHashTable();
        bos.ekle(null);
        bos.ekle(ucusOlustur(null));
        kontrol("null ucus veya kod eklenmemeli", bos.ucusSayisi() == 0);
        kontrol("null kod aranirsa null donmeli", bos.ara(null) == null);
        kontrol("null kod silinirse false donmeli", !bos.sil(null));

        // zincirKodlari: ekran gercek zincir sirasini gostersin diye salt okunur erisim
        // 8 kovada tek harfli kodun kovasi harf kodu % 8: A=65, I=73, Q=81 hepsi 1. kovaya duser
        UcusHashTable zincir = new UcusHashTable(8);
        zincir.ekle(ucusOlustur("A"));
        zincir.ekle(ucusOlustur("I"));
        zincir.ekle(ucusOlustur("Q"));
        zincir.ekle(ucusOlustur("B"));
        String[] kova1 = zincir.zincirKodlari(1);
        kontrol("zincirKodlari son ekleneni basta vermeli",
                kova1.length == 3 && kova1[0].equals("Q") && kova1[1].equals("I") && kova1[2].equals("A"));
        kontrol("zincirKodlari diger kovada yalniz kendi ucusunu vermeli",
                zincir.zincirKodlari(2).length == 1 && zincir.zincirKodlari(2)[0].equals("B"));
        kontrol("zincirKodlari bos kovada bos dizi vermeli", zincir.zincirKodlari(0).length == 0);
        kontrol("zincirKodlari sinir disinda bos dizi vermeli",
                zincir.zincirKodlari(-1).length == 0 && zincir.zincirKodlari(8).length == 0);
        kova1[0] = "DEGISTI";
        kontrol("zincirKodlari tabloyu degistirmemeli",
                zincir.zincirKodlari(1)[0].equals("Q") && zincir.ucusSayisi() == 4 && zincir.ara("Q") != null);
        zincir.sil("I");
        String[] silinince = zincir.zincirKodlari(1);
        kontrol("silinen kod zincirden cikmali", silinince.length == 2
                && silinince[0].equals("Q") && silinince[1].equals("A"));

        System.out.println("\nToplam: " + toplam + ", gecen: " + (toplam - hataSayisi) + ", kalan: " + hataSayisi);
        System.out.println(hataSayisi == 0 ? "Tum testler gecti." : "Hata sayisi: " + hataSayisi);
        if (hataSayisi > 0) {
            System.exit(1);
        }
    }
}
