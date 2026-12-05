package airbridge;

import airbridge.datastructures.YolcuBagliListe;
import airbridge.datastructures.YolcuBagliListe.EklemeSonucu;
import airbridge.model.YolcuNode;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.StringJoiner;
import java.util.stream.Collectors;

// Yolcu bagli listesini ve yolcular.abg kaliciligini elle kontrol eden basit test (kutuphane kullanmadan)
// Gercek yolcular.abg'ye dokunmaz, gecici bir dosya kullanir.
// Calistirma: javac -d out -sourcepath src test/airbridge/YolcuBagliListeTest.java && java -cp out airbridge.YolcuBagliListeTest
public class YolcuBagliListeTest {
    static final StringJoiner kalanTestler = new StringJoiner(", ");

    static void kontrol(String ad, boolean sonuc) {
        System.out.println((sonuc ? "GECTI  " : "KALDI  ") + ad);
        if (!sonuc) {
            kalanTestler.add(ad);
        }
    }

    // Listedeki yolcularin TC'lerini sirasiyla "111,222" seklinde verir
    static String tcSirasi(YolcuBagliListe liste) {
        return liste.stream().map(yolcu -> yolcu.tcNo).collect(Collectors.joining(","));
    }

    static String dosyaIcerigi(Path yol) throws IOException {
        return Files.readString(yol, StandardCharsets.UTF_8);
    }

    public static void main(String[] args) throws IOException {
        Path yol = Path.of(System.getProperty("java.io.tmpdir"), "airbridge-test-yolcular.abg");
        Files.deleteIfExists(yol);
        DosyaYoneticisi.yolcuDosyasiniDegistir(yol);

        YolcuBagliListe liste = new YolcuBagliListe();
        kontrol("yeni liste bos olmali", liste.yolcuSayisi() == 0 && !liste.iterator().hasNext());
        kontrol("bos listede arama null donmeli", liste.yolcuAra("111") == null);
        kontrol("bos listede silme false donmeli", !liste.yolcuSil("111"));

        // ekleme ve temizleme
        kontrol("gecerli yolcu eklenmeli",
                liste.yolcuEkleDetayli("111", "Ali Yılmaz", "B1", "1a", "TK1") == EklemeSonucu.BASARILI);
        kontrol("koltuk no buyuk harfe cevrilmeli", liste.yolcuAra("111").koltukNo.equals("1A"));
        kontrol("Turkce sistemde de 'i' -> 'I' olmali",
                liste.yolcuEkleDetayli("222", "Ayşe Kaya", "B2", "2i", "TK1") == EklemeSonucu.BASARILI
                && liste.yolcuAra("222").koltukNo.equals("2I"));
        kontrol("bastaki/sondaki bosluklar atilmali",
                liste.yolcuEkleDetayli("  333 ", " Şule Çelik ", " B3", "3C ", "TK1") == EklemeSonucu.BASARILI
                && liste.yolcuAra("333").adSoyad.equals("Şule Çelik"));
        kontrol("ekleme sirasi korunmali", tcSirasi(liste).equals("111,222,333"));

        // hatali girisler
        kontrol("bos alan reddedilmeli",
                liste.yolcuEkleDetayli("", "X", "B9", "9A", "TK1") == EklemeSonucu.BOS_ALAN
                && liste.yolcuEkleDetayli("999", "   ", "B9", "9A", "TK1") == EklemeSonucu.BOS_ALAN
                && liste.yolcuEkleDetayli("999", "X", null, "9A", "TK1") == EklemeSonucu.BOS_ALAN);
        kontrol("';' iceren alan reddedilmeli",
                liste.yolcuEkleDetayli("999", "Ali;Veli", "B9", "9A", "TK1") == EklemeSonucu.GECERSIZ_KARAKTER);
        kontrol("dolu koltuk (kucuk harfle de) reddedilmeli",
                liste.yolcuEkleDetayli("999", "X", "B9", "1a", "TK1") == EklemeSonucu.KOLTUK_DOLU);
        kontrol("ayni TC reddedilmeli",
                liste.yolcuEkleDetayli("111", "X", "B9", "9A", "TK1") == EklemeSonucu.YOLCU_ZATEN_VAR);
        kontrol("ayni bilet no reddedilmeli",
                liste.yolcuEkleDetayli("999", "X", "B1", "9A", "TK1") == EklemeSonucu.YOLCU_ZATEN_VAR);
        kontrol("baska yolcunun bilet no'su TC olarak kullanilamamali",
                liste.yolcuEkleDetayli("B2", "X", "B9", "9A", "TK1") == EklemeSonucu.YOLCU_ZATEN_VAR);
        kontrol("eski boolean yolcuEkle de reddetmeli", !liste.yolcuEkle("111", "X", "B9", "9A", "TK1"));
        kontrol("reddedilenler listeye eklenmemeli", liste.yolcuSayisi() == 3);

        // arama ve gezinme
        YolcuNode ali = liste.yolcuAra("111");
        kontrol("TC ve bilet no ile ayni yolcu bulunmali", ali != null && liste.yolcuAra("B1") == ali);
        StringJoiner gezilenler = new StringJoiner(",");
        for (YolcuNode yolcu : liste) {
            gezilenler.add(yolcu.tcNo);
        }
        kontrol("for-each tum yolculari sirasiyla gezmeli", gezilenler.toString().equals("111,222,333"));
        Iterator<YolcuNode> it = liste.iterator();
        it.next();
        it.next();
        it.next();
        boolean hataVerdi = false;
        try {
            it.next();
        } catch (NoSuchElementException e) {
            hataVerdi = true;
        }
        kontrol("iterator sonunda NoSuchElementException vermeli", hataVerdi);

        // dosya kaydi
        String icerik = dosyaIcerigi(yol);
        kontrol("eklenen 3 yolcu dosyada olmali", icerik.lines().count() == 3);
        kontrol("dosya UTF-8 olmali ve Turkce harfler korunmali",
                icerik.contains("Ali Yılmaz") && icerik.contains("Ayşe Kaya") && icerik.contains("Şule Çelik"));
        kontrol("her satir 5 alanli olmali", icerik.lines().allMatch(s -> s.split(";", -1).length == 5));
        kontrol("reddedilen kayit dosyaya yazilmamali", !icerik.contains("Ali;Veli") && !icerik.contains("B9"));

        // silme: bas, orta, son
        kontrol("ortadaki yolcu silinmeli", liste.yolcuSil("B2") && tcSirasi(liste).equals("111,333"));
        kontrol("bastaki yolcu silinmeli", liste.yolcuSil("111") && tcSirasi(liste).equals("333"));
        kontrol("son yolcu silinmeli", liste.yolcuSil("333") && liste.yolcuSayisi() == 0);
        kontrol("olmayan yolcu silinememeli", !liste.yolcuSil("111"));
        kontrol("silinenler dosyadan da gitmeli", dosyaIcerigi(yol).isBlank());

        // dosyadan yukleme dosyaya tekrar yazmamali ve cakismalari almamali
        liste.yolcuEkleDetayli("444", "Zeynep", "B4", "4D", "TK1");
        String yuklemedenOnce = dosyaIcerigi(yol);
        kontrol("dosyadan yukleme eklemeli", liste.dosyadanYolcuEkle("555", "Mert", "B5", "5E", "TK1"));
        kontrol("dosyadan yukleme dosyaya yazmamali", dosyaIcerigi(yol).equals(yuklemedenOnce));
        kontrol("dosyadan yuklemede dolu koltuk alinmamali", !liste.dosyadanYolcuEkle("666", "Can", "B6", "4d", "TK1"));
        kontrol("dosyadan yuklemede ayni kimlik alinmamali", !liste.dosyadanYolcuEkle("B4", "Can", "B6", "6F", "TK1"));

        // ucus silinince sadece o ucusun yolculari dosyadan temizlenmeli
        YolcuBagliListe tk2 = new YolcuBagliListe();
        tk2.yolcuEkleDetayli("777", "Elif", "B7", "1A", "TK2");
        DosyaYoneticisi.ucusunYolculariniDosyadanSil("TK1");
        String kalan = dosyaIcerigi(yol);
        kontrol("ucus silinince yalniz o ucusun satirlari gitmeli",
                !kalan.contains(";TK1") && kalan.contains("777;Elif;B7;1A;TK2"));

        Files.deleteIfExists(yol);

        System.out.println(kalanTestler.length() == 0 ? "\nTum testler gecti." : "\nKalan testler: " + kalanTestler);
    }
}
