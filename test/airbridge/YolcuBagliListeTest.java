package airbridge;

import airbridge.datastructures.YolcuBagliListe;
import airbridge.datastructures.YolcuBagliListe.EklemeSonucu;
import airbridge.model.YolcuNode;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.StringJoiner;
import java.util.stream.Collectors;

// Yolcu bagli listesini ve yolcular.abg kaliciligini elle kontrol eden basit test (kutuphane kullanmadan)
// Gercek yolcular.abg'ye dokunmaz; gecici bir dizinde calisir, sonda temizler, cwd'ye dosya yazmaz.
// Calistirma: javac -d out -sourcepath src test/airbridge/YolcuBagliListeTest.java && java -cp out airbridge.YolcuBagliListeTest
public class YolcuBagliListeTest {
    static final StringJoiner kalanTestler = new StringJoiner(", ");
    static int toplam = 0;
    static int kalan = 0;

    static void kontrol(String ad, boolean sonuc) {
        toplam++;
        System.out.println((sonuc ? "GECTI  " : "KALDI  ") + ad);
        if (!sonuc) {
            kalan++;
            kalanTestler.add(ad);
        }
    }

    // Listedeki yolcularin TC'lerini sirasiyla "111...,222..." seklinde verir
    static String tcSirasi(YolcuBagliListe liste) {
        return liste.stream().map(yolcu -> yolcu.tcNo).collect(Collectors.joining(","));
    }

    static String dosyaIcerigi(Path yol) throws IOException {
        return Files.readString(yol, StandardCharsets.UTF_8);
    }

    public static void main(String[] args) throws IOException {
        Path gecici = Files.createTempDirectory("airbridge-test");
        Path yol = gecici.resolve("yolcular.abg");
        DosyaYoneticisi.yolcuDosyasiniDegistir(yol);

        YolcuBagliListe liste = new YolcuBagliListe();
        kontrol("yeni liste bos olmali", liste.yolcuSayisi() == 0 && !liste.iterator().hasNext());
        kontrol("bos listede arama null donmeli", liste.yolcuAra("11111111111") == null);
        kontrol("bos listede silme false donmeli", !liste.yolcuSil("11111111111"));

        // ekleme ve temizleme
        kontrol("gecerli yolcu eklenmeli",
                liste.yolcuEkleDetayli("11111111111", "Ali Yılmaz", "B1", "1a", "TK1") == EklemeSonucu.BASARILI);
        kontrol("koltuk no buyuk harfe cevrilmeli", liste.yolcuAra("11111111111").koltukNo.equals("1A"));
        kontrol("koltuk harfi kucukse buyutulup saklanmali",
                liste.yolcuEkleDetayli("22222222222", "Ayşe Kaya", "PAS1234", "2b", "TK1") == EklemeSonucu.BASARILI
                && liste.yolcuAra("22222222222").koltukNo.equals("2B"));
        kontrol("bastaki/sondaki bosluklar atilmali",
                liste.yolcuEkleDetayli("  33333333333 ", " Şule Çelik ", " B3", "3C ", "TK1") == EklemeSonucu.BASARILI
                && liste.yolcuAra("33333333333").adSoyad.equals("Şule Çelik"));
        kontrol("ekleme sirasi korunmali", tcSirasi(liste).equals("11111111111,22222222222,33333333333"));

        // hatali girisler
        kontrol("bos alan reddedilmeli",
                liste.yolcuEkleDetayli("", "X", "B9", "9A", "TK1") == EklemeSonucu.BOS_ALAN
                && liste.yolcuEkleDetayli("99999999999", "   ", "B9", "9A", "TK1") == EklemeSonucu.BOS_ALAN
                && liste.yolcuEkleDetayli("99999999999", "X", null, "9A", "TK1") == EklemeSonucu.BOS_ALAN);
        kontrol("';' iceren alan reddedilmeli",
                liste.yolcuEkleDetayli("99999999999", "Ali;Veli", "B9", "9A", "TK1") == EklemeSonucu.GECERSIZ_KARAKTER);
        kontrol("';' denetimi kimlik denetiminden once gelmeli",
                liste.yolcuEkleDetayli("AB;1", "X", "B9", "9A", "TK1") == EklemeSonucu.GECERSIZ_KARAKTER);
        kontrol("gecersiz kimlik reddedilmeli",
                liste.yolcuEkleDetayli("123", "X", "B9", "9A", "TK1") == EklemeSonucu.GECERSIZ_KIMLIK
                && liste.yolcuEkleDetayli("1234567890", "X", "B9", "9A", "TK1") == EklemeSonucu.GECERSIZ_KIMLIK);
        kontrol("gecersiz bilet reddedilmeli",
                liste.yolcuEkleDetayli("99999999999", "X", "B", "9A", "TK1") == EklemeSonucu.GECERSIZ_BILET
                && liste.yolcuEkleDetayli("99999999999", "X", "B 9", "9A", "TK1") == EklemeSonucu.GECERSIZ_BILET);
        kontrol("gecersiz koltuk reddedilmeli",
                liste.yolcuEkleDetayli("99999999999", "X", "B9", "13A", "TK1") == EklemeSonucu.GECERSIZ_KOLTUK
                && liste.yolcuEkleDetayli("99999999999", "X", "B9", "07C", "TK1") == EklemeSonucu.GECERSIZ_KOLTUK
                && liste.yolcuEkleDetayli("99999999999", "X", "B9", "ZZZ999", "TK1") == EklemeSonucu.GECERSIZ_KOLTUK);
        kontrol("dogrulama sirasi: kimlik, bilet, koltuk",
                liste.yolcuEkleDetayli("123", "X", "B", "13A", "TK1") == EklemeSonucu.GECERSIZ_KIMLIK
                && liste.yolcuEkleDetayli("99999999999", "X", "B", "13A", "TK1") == EklemeSonucu.GECERSIZ_BILET);
        kontrol("yeni sonuclarin mesaji dolu olmali",
                !EklemeSonucu.GECERSIZ_KIMLIK.getMesaj().isBlank()
                && !EklemeSonucu.GECERSIZ_BILET.getMesaj().isBlank()
                && !EklemeSonucu.GECERSIZ_KOLTUK.getMesaj().isBlank());
        Locale eskiYerel = Locale.getDefault();
        Locale.setDefault(Locale.forLanguageTag("tr-TR"));
        kontrol("Turkce yerelde '1i' koltugu reddedilmeli",
                liste.yolcuEkleDetayli("99999999999", "X", "B9", "1i", "TK1") == EklemeSonucu.GECERSIZ_KOLTUK);
        Locale.setDefault(eskiYerel);
        kontrol("dolu koltuk (kucuk harfle de) reddedilmeli",
                liste.yolcuEkleDetayli("99999999999", "X", "B9", "1a", "TK1") == EklemeSonucu.KOLTUK_DOLU);
        kontrol("ayni TC reddedilmeli",
                liste.yolcuEkleDetayli("11111111111", "X", "B9", "9A", "TK1") == EklemeSonucu.YOLCU_ZATEN_VAR);
        kontrol("ayni bilet no reddedilmeli",
                liste.yolcuEkleDetayli("99999999999", "X", "B1", "9A", "TK1") == EklemeSonucu.YOLCU_ZATEN_VAR);
        kontrol("baska yolcunun bilet no'su TC olarak kullanilamamali",
                liste.yolcuEkleDetayli("PAS1234", "X", "B9", "9A", "TK1") == EklemeSonucu.YOLCU_ZATEN_VAR);
        kontrol("eski boolean yolcuEkle de reddetmeli", !liste.yolcuEkle("11111111111", "X", "B9", "9A", "TK1"));
        kontrol("reddedilenler listeye eklenmemeli", liste.yolcuSayisi() == 3);

        // arama ve gezinme
        YolcuNode ali = liste.yolcuAra("11111111111");
        kontrol("TC ve bilet no ile ayni yolcu bulunmali", ali != null && liste.yolcuAra("B1") == ali);
        StringJoiner gezilenler = new StringJoiner(",");
        for (YolcuNode yolcu : liste) {
            gezilenler.add(yolcu.tcNo);
        }
        kontrol("for-each tum yolculari sirasiyla gezmeli", gezilenler.toString().equals("11111111111,22222222222,33333333333"));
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
        kontrol("ortadaki yolcu silinmeli", liste.yolcuSil("PAS1234") && tcSirasi(liste).equals("11111111111,33333333333"));
        kontrol("bastaki yolcu silinmeli", liste.yolcuSil("11111111111") && tcSirasi(liste).equals("33333333333"));
        kontrol("son yolcu silinmeli", liste.yolcuSil("33333333333") && liste.yolcuSayisi() == 0);
        kontrol("olmayan yolcu silinememeli", !liste.yolcuSil("11111111111"));
        kontrol("silinenler dosyadan da gitmeli", dosyaIcerigi(yol).isBlank());

        // dosyadan yukleme dosyaya tekrar yazmamali ve cakismalari almamali
        liste.yolcuEkleDetayli("44444444444", "Zeynep", "B4", "4D", "TK1");
        String yuklemedenOnce = dosyaIcerigi(yol);
        kontrol("dosyadan yukleme eklemeli", liste.dosyadanYolcuEkle("55555555555", "Mert", "B5", "5E", "TK1"));
        kontrol("dosyadan yukleme dosyaya yazmamali", dosyaIcerigi(yol).equals(yuklemedenOnce));
        kontrol("dosyadan yukleme bicim dogrulamaz (eski satirlar yuklenir)",
                liste.dosyadanYolcuEkle("111", "Eski Yolcu", "X", "ZZZ999", "TK1")
                && liste.yolcuAra("111") != null && dosyaIcerigi(yol).equals(yuklemedenOnce));
        kontrol("dosyadan yuklemede dolu koltuk alinmamali", !liste.dosyadanYolcuEkle("66666666666", "Can", "B6", "4d", "TK1"));
        kontrol("dosyadan yuklemede ayni kimlik alinmamali", !liste.dosyadanYolcuEkle("B4", "Can", "B6", "6F", "TK1"));

        // ucus silinince sadece o ucusun yolculari dosyadan temizlenmeli
        YolcuBagliListe tk2 = new YolcuBagliListe();
        tk2.yolcuEkleDetayli("77777777777", "Elif", "B7", "1A", "TK2");
        DosyaYoneticisi.ucusunYolculariniDosyadanSil("TK1");
        String kalanIcerik = dosyaIcerigi(yol);
        kontrol("ucus silinince yalniz o ucusun satirlari gitmeli",
                !kalanIcerik.contains(";TK1") && kalanIcerik.contains("77777777777;Elif;B7;1A;TK2"));

        // ORTA 3: silme yalniz gorunen yolcunun kendi satirini kaldirmali.
        // Ayni ucus+koltukta ikinci satir yuklenmez ama dosyada durur; silmede o da gitmemeli.
        String gorunen = "11111111111;Ali;B1;1A;TK5";
        String gizli = "22222222222;Veli;B2;1A;TK5";
        Files.writeString(yol, gorunen + "\n" + gizli + "\n" + gorunen + "\n", StandardCharsets.UTF_8);
        YolcuBagliListe tk5 = new YolcuBagliListe();
        boolean ilkYuklendi = tk5.dosyadanYolcuEkle("11111111111", "Ali", "B1", "1A", "TK5");
        boolean gizliYuklendi = tk5.dosyadanYolcuEkle("22222222222", "Veli", "B2", "1A", "TK5");
        kontrol("ayni koltuktaki ikinci satir yuklenmemeli", ilkYuklendi && !gizliYuklendi && tk5.yolcuSayisi() == 1);
        kontrol("gorunen yolcu silinmeli", tk5.yolcuSil("11111111111") && tk5.yolcuSayisi() == 0);
        String silmeSonrasi = dosyaIcerigi(yol);
        kontrol("gizli satir silmeden sonra dosyada kalmali", silmeSonrasi.contains(gizli));
        kontrol("ayni satirin yalniz bir kopyasi silinmeli",
                silmeSonrasi.lines().filter(s -> s.equals(gorunen)).count() == 1
                && silmeSonrasi.lines().count() == 2);

        // Y1 / ORTA 2: dosyaya yazilamazsa yolcu listeye girmemeli, BASARILI denmemeli
        DosyaYoneticisi.yolcuDosyasiniDegistir(gecici.resolve("olmayan-klasor").resolve("yolcular.abg"));
        YolcuBagliListe yazilamayan = new YolcuBagliListe();
        EklemeSonucu kayitSonucu = yazilamayan.yolcuEkleDetayli("88888888888", "Deniz", "B8", "2A", "TK3");
        kontrol("yazilamayan dosyada KAYIT_HATASI donmeli", kayitSonucu == EklemeSonucu.KAYIT_HATASI);
        kontrol("KAYIT_HATASI mesaji", "Yolcu dosyaya yazilamadi, kayit eklenmedi.".equals(kayitSonucu.getMesaj()));
        kontrol("yazilamayan yolcu listeye eklenmemeli",
                yazilamayan.yolcuSayisi() == 0 && yazilamayan.yolcuAra("88888888888") == null);
        kontrol("eski boolean yolcuEkle de false donmeli",
                !yazilamayan.yolcuEkle("88888888888", "Deniz", "B8", "2A", "TK3"));
        kontrol("yolcuyuDosyayaEkle yazamayinca false donmeli",
                !DosyaYoneticisi.yolcuyuDosyayaEkle(new YolcuNode("88888888888", "Deniz", "B8", "2A", "TK3")));
        DosyaYoneticisi.yolcuDosyasiniDegistir(yol);
        kontrol("yolcuyuDosyayaEkle yazinca true donmeli",
                DosyaYoneticisi.yolcuyuDosyayaEkle(new YolcuNode("88888888888", "Deniz", "B8", "2A", "TK3"))
                && dosyaIcerigi(yol).contains("88888888888;Deniz;B8;2A;TK3"));

        Files.deleteIfExists(yol);
        Files.deleteIfExists(gecici);

        System.out.println("\nToplam: " + toplam + ", gecen: " + (toplam - kalan) + ", kalan: " + kalan);
        System.out.println(kalanTestler.length() == 0 ? "Tum testler gecti." : "Kalan testler: " + kalanTestler);
        if (kalan > 0) {
            System.exit(1);
        }
    }
}
