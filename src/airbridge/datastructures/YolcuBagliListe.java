package airbridge.datastructures;

import airbridge.DosyaYoneticisi;
import airbridge.model.YolcuNode;
import java.util.Iterator;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

// Bir ucusa ait yolculari tutan tek yonlu bagli liste.
// Iterable oldugu icin disaridan for-each ve stream ile gezilebilir, head disariya acilmaz.
public class YolcuBagliListe implements Iterable<YolcuNode> {

    // Yolcu ekleme isleminin sonucu; arayuz kullaniciya dogru mesaji gosterebilsin diye
    public enum EklemeSonucu {
        BASARILI("Yolcu kaydi olusturuldu."),
        BOS_ALAN("Lutfen tum alanlari doldurun."),
        GECERSIZ_KARAKTER("Alanlarda ';' karakteri kullanilamaz."),
        KOLTUK_DOLU("Bu koltuk bu ucusta zaten dolu."),
        YOLCU_ZATEN_VAR("Bu TC/Pasaport veya bilet no ile bu ucusta zaten bir yolcu var.");

        private final String mesaj;

        EklemeSonucu(String mesaj) {
            this.mesaj = mesaj;
        }

        public String getMesaj() {
            return mesaj;
        }
    }

    private YolcuNode head;

    public YolcuBagliListe() {
        this.head = null;
    }

    // Yeni yolcuyu dogrular, listenin sonuna ekler ve yolcular.abg dosyasina kaydeder.
    // Bos alan, ';' karakteri, dolu koltuk veya ayni kimlik varsa eklemez ve nedenini doner.
    public EklemeSonucu yolcuEkleDetayli(String tcNo, String adSoyad, String biletNo, String koltukNo, String ucusKodu) {
        String tc = temizle(tcNo);
        String ad = temizle(adSoyad);
        String bilet = temizle(biletNo);
        // Locale.ROOT: Turkce sistemde "1i" -> "1İ" olmasin
        String koltuk = temizle(koltukNo).toUpperCase(Locale.ROOT);
        String kod = (ucusKodu == null) ? "" : ucusKodu;

        if (Stream.of(tc, ad, bilet, koltuk, kod).anyMatch(String::isEmpty)) {
            return EklemeSonucu.BOS_ALAN;
        }

        // ';' dosyada alan ayiraci, iceren kayit program yeniden acilinca kaybolurdu
        if (Stream.of(tc, ad, bilet, koltuk, kod).anyMatch(alan -> alan.contains(";"))) {
            return EklemeSonucu.GECERSIZ_KARAKTER;
        }

        EklemeSonucu cakisma = cakismaKontrolEt(tc, bilet, koltuk);
        if (cakisma != EklemeSonucu.BASARILI) {
            return cakisma;
        }

        YolcuNode yeniYolcu = new YolcuNode(tc, ad, bilet, koltuk, kod);
        sonaEkle(yeniYolcu);
        DosyaYoneticisi.yolcuyuDosyayaEkle(yeniYolcu);
        return EklemeSonucu.BASARILI;
    }

    // Konsol menusunun kullandigi eski imza: yolcu eklendiyse true doner
    public boolean yolcuEkle(String tcNo, String adSoyad, String biletNo, String koltukNo, String ucusKodu) {
        return yolcuEkleDetayli(tcNo, adSoyad, biletNo, koltukNo, ucusKodu) == EklemeSonucu.BASARILI;
    }

    // Program acilisinda yolcular.abg'den okunan yolcuyu listeye ekler,
    // kayit zaten dosyada oldugu icin tekrar dosyaya yazmaz
    public boolean dosyadanYolcuEkle(String tcNo, String adSoyad, String biletNo, String koltukNo, String ucusKodu) {
        if (cakismaKontrolEt(tcNo, biletNo, koltukNo) != EklemeSonucu.BASARILI) {
            return false;
        }

        sonaEkle(new YolcuNode(tcNo, adSoyad, biletNo, koltukNo, ucusKodu));
        return true;
    }

    // Ayni ucusta ayni koltuk veya ayni kimlik iki kez kullanilamaz.
    // TC ve bilet no birbirine karsi da kontrol edilir; boylece "TC veya bilet no" ile
    // yapilan arama/silme her zaman tek bir yolcuyu bulur.
    private EklemeSonucu cakismaKontrolEt(String tc, String bilet, String koltuk) {
        if (koltukDoluMu(koltuk)) {
            return EklemeSonucu.KOLTUK_DOLU;
        }
        if (yolcuAra(tc) != null || yolcuAra(bilet) != null) {
            return EklemeSonucu.YOLCU_ZATEN_VAR;
        }
        return EklemeSonucu.BASARILI;
    }

    // null'u bos metne cevirir, bastaki/sondaki bosluklari atar
    private static String temizle(String deger) {
        return (deger == null) ? "" : deger.strip();
    }

    // Dugumu listenin sonuna baglar (dosyaya yazmaz)
    private void sonaEkle(YolcuNode yeniYolcu) {
        // liste bossa ilk yolcu head
        if (head == null) {
            head = yeniYolcu;
            return;
        }

        // son dugume git
        YolcuNode son = head;
        while (son.next != null) {
            son = son.next;
        }
        son.next = yeniYolcu;
    }

    // Verilen koltukta bu ucusta oturan bir yolcu var mi kontrol eder
    public boolean koltukDoluMu(String koltukNo) {
        return stream().anyMatch(yolcu -> yolcu.koltukNo.equalsIgnoreCase(koltukNo));
    }

    // TC/pasaport no veya bilet no ile yolcuyu bulup listeden koparir
    public boolean yolcuSil(String aranan) {
        if (head == null) {
            return false;
        }

        // silinecek yolcu head ise head'i bir sonrakine kaydir
        if (head.kimligiEslesir(aranan)) {
            YolcuNode silinen = head;
            head = head.next;
            DosyaYoneticisi.yolcuyuDosyadanSil(silinen);
            return true;
        }

        // bir onceki dugumu tutarak ilerle ki baglantiyi atlatabilelim
        for (YolcuNode onceki = head; onceki.next != null; onceki = onceki.next) {
            if (onceki.next.kimligiEslesir(aranan)) {
                YolcuNode silinen = onceki.next;
                onceki.next = silinen.next;
                DosyaYoneticisi.yolcuyuDosyadanSil(silinen);
                return true;
            }
        }

        return false; // yolcu bulunamadi
    }

    // TC/pasaport no veya bilet no ile yolcuyu bulur, yoksa null doner
    public YolcuNode yolcuAra(String aranan) {
        return stream()
                .filter(yolcu -> yolcu.kimligiEslesir(aranan))
                .findFirst()
                .orElse(null);
    }

    // Ucustaki toplam yolcu sayisi
    public int yolcuSayisi() {
        return (int) stream().count();
    }

    // Ucustaki tum yolculari alt alta ekrana yazdirir
    public void yolculariGoster() {
        YolcuNode[] yolcular = stream().toArray(YolcuNode[]::new);

        if (yolcular.length == 0) {
            System.out.println("Bu ucusa kayitli yolcu bulunmamaktadir.");
            return;
        }

        IntStream.range(0, yolcular.length).forEach(i -> System.out.println((i + 1) + ") "
                + yolcular[i].adSoyad
                + " | TC/Pasaport: " + yolcular[i].tcNo
                + " | Bilet: " + yolcular[i].biletNo
                + " | Koltuk: " + yolcular[i].koltukNo
                + " | Ucus: " + yolcular[i].ucusKodu));
    }

    // Listeyi bastan sona gezen iterator; for-each dongusu bunu kullanir
    @Override
    public Iterator<YolcuNode> iterator() {
        return new Iterator<>() {
            private YolcuNode siradaki = head;

            @Override
            public boolean hasNext() {
                return siradaki != null;
            }

            @Override
            public YolcuNode next() {
                if (siradaki == null) {
                    throw new NoSuchElementException("Listede baska yolcu yok");
                }
                YolcuNode yolcu = siradaki;
                siradaki = siradaki.next;
                return yolcu;
            }
        };
    }

    // Yolculari stream olarak verir (filtreleme, sayma, arama icin)
    public Stream<YolcuNode> stream() {
        return StreamSupport.stream(spliterator(), false);
    }
}
