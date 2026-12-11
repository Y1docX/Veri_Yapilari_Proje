package airbridge.datastructures;

import airbridge.DosyaYoneticisi;
import airbridge.UcusKurallari;
import airbridge.model.FlightStatus;
import airbridge.model.UcusNode;
import java.util.Locale;

public class UcusBagliListe {

    private UcusNode head;

    // Ayristirilamayan ucuslar.abg satirlari: listeye girmez ama her kayitta aynen geri yazilir
    private DinamikDizi<String> bozukSatirlar;

    // Dosya okunamadiysa (UTF-8 degil, erisim yok) uzerine bos liste yazmamak icin
    private boolean dosyaOkunamadi;

    // yolcular.abg'de yuklenemeyen (bozuk veya cakisan) satir sayisi; satirlar dosyada aynen durur
    private int bozukYolcuSatirlari;

    public UcusBagliListe() {
        head = null;
        bozukSatirlar = new DinamikDizi<>();
        dosyaOkunamadi = false;
    }

    // null = ucus eklenebilir. Listeyi ve dugumu degistirmez.
    public String ucusEkleHatasi(UcusNode yeniUcus) {
        String hata = dosyaHatasi();
        if (hata != null) {
            return hata;
        }
        hata = UcusKurallari.ucusHatasi(yeniUcus);
        if (hata != null) {
            return hata;
        }
        String kod = UcusKurallari.ucusKoduNormalle(yeniUcus.ucusKodu);
        UcusNode gecici = head;
        while (gecici != null) {
            if (gecici.ucusKodu.equalsIgnoreCase(kod)) {
                return "Bu ucus kodu zaten kayitli.";
            }
            gecici = gecici.next;
        }
        // bozuk satirdaki ucus listede gorunmez; ayni kodla ekleme, o ucusun yolcu satirlarini silerdi
        if (bozukSatirdaKodVarMi(kod)) {
            return "Bu kodlu satir ucuslar.abg'de bozuk durumda; once dosyada duzeltin.";
        }
        return null;
    }

    // bozuk satirin kodu ilk alandan okunur (alan sayisi yanlis olsa da ilk alan genelde koddur)
    private boolean bozukSatirdaKodVarMi(String kod) {
        for (int i = 0; i < bozukSatirlar.boyut(); i++) {
            // -1 ile bolunur: ";;;;" gibi satirda split bos dizi dondurur ve [0] cokerdi
            String satirKodu = bozukSatirlar.getir(i).split(";", -1)[0].trim().toUpperCase(Locale.ROOT);
            if (satirKodu.equals(kod)) {
                return true;
            }
        }
        return false;
    }

    public boolean ucusEkle(UcusNode yeniUcus) {
        if (ucusEkleHatasi(yeniUcus) != null) {
            return false;
        }

        // Swing ham girdi yolluyor: reddetmek yerine bicimi duzeltiyoruz ("9:30" -> "09:30")
        yeniUcus.ucusKodu = UcusKurallari.ucusKoduNormalle(yeniUcus.ucusKodu);
        yeniUcus.ucakId = yeniUcus.ucakId.trim();
        yeniUcus.havayolu = yeniUcus.havayolu.trim();
        yeniUcus.kalkisYeri = yeniUcus.kalkisYeri.trim();
        yeniUcus.varisYeri = yeniUcus.varisYeri.trim();
        yeniUcus.tarih = UcusKurallari.tarihNormalle(yeniUcus.tarih);
        yeniUcus.kalkisSaati = UcusKurallari.saatNormalle(yeniUcus.kalkisSaati);
        yeniUcus.varisSaati = UcusKurallari.saatNormalle(yeniUcus.varisSaati);
        yeniUcus.next = null;

        sonaEkle(yeniUcus);

        if (!ucuslariKaydet()) {
            // dosyaya yazilamadiysa bellekte de olmasin
            sondakiniKopar(yeniUcus);
            return false;
        }

        // Ayni koda ait eski (yetim) yolcu satirlari yeni ucusa baglanmasin
        DosyaYoneticisi.ucusunYolculariniDosyadanSil(yeniUcus.ucusKodu);
        return true;
    }

    private void sonaEkle(UcusNode ucus) {
        if (head == null) {
            head = ucus;
            return;
        }
        UcusNode gecici = head;
        while (gecici.next != null) {
            gecici = gecici.next;
        }
        gecici.next = ucus;
    }

    // ucusEkle'de kayit basarisiz olunca son eklenen dugumu listeden cikarir
    private void sondakiniKopar(UcusNode ucus) {
        if (head == ucus) {
            head = null;
            return;
        }
        UcusNode gecici = head;
        while (gecici != null && gecici.next != ucus) {
            gecici = gecici.next;
        }
        if (gecici != null) {
            gecici.next = null;
        }
    }

    public void ucuslariListele() {
        if (head == null) {
            System.out.println("Henuz ucus eklenmedi.");
            return;
        }

        UcusNode gecici = head;
        while (gecici != null) {
            System.out.println("Ucus Kodu: " + gecici.ucusKodu
                    + " | " + gecici.kalkisYeri + " -> " + gecici.varisYeri
                    + " | Saat: " + gecici.kalkisSaati
                    + " | Durum: " + gecici.durum.getLabel());
            System.out.println("--------------------");
            gecici = gecici.next;
        }
    }

    // false ise ucus listede kalir: cagiran hash tablosundan da silmemeli
    public boolean ucusSil(String ucusKodu) {
        if (head == null || dosyaOkunamadi) {
            return false;
        }

        // silinecek dugumu ve bir oncekini bul (bas ise onceki null)
        UcusNode onceki = null;
        UcusNode silinen = head;
        while (silinen != null && !silinen.ucusKodu.equals(ucusKodu)) {
            onceki = silinen;
            silinen = silinen.next;
        }
        if (silinen == null) {
            return false;
        }

        if (onceki == null) {
            head = silinen.next;
        } else {
            onceki.next = silinen.next;
        }

        if (!ucuslariKaydet()) {
            // dosyaya yazilamadiysa dugum ayni yerine geri baglanir, liste ile dosya ayni kalir
            if (onceki == null) {
                head = silinen;
            } else {
                onceki.next = silinen;
            }
            return false;
        }
        // Ucus dosyadan da silindiyse yolcu satirlarini temizler
        DosyaYoneticisi.ucusunYolculariniDosyadanSil(ucusKodu);
        return true;
    }

    public boolean durumGuncelle(String ucusKodu, FlightStatus yeniDurum) {
        if (yeniDurum == null) {
            return false;
        }
        UcusNode ucus = ucusBul(ucusKodu);
        if (ucus == null) {
            return false;
        }
        ucus.durum = yeniDurum;
        return ucuslariKaydet();
    }

    // Listedeki ucuslar + bozuk satirlar, tek atomik yazma. Dosya okunamadiysa hic yazmaz.
    public boolean ucuslariKaydet() {
        if (dosyaOkunamadi) {
            return false;
        }
        StringBuilder tumVeriler = new StringBuilder();
        UcusNode gecici = head;
        while (gecici != null) {
            tumVeriler.append(dosyaFormatinaCevir(gecici)).append("\n");
            gecici = gecici.next;
        }
        for (int i = 0; i < bozukSatirlar.boyut(); i++) {
            tumVeriler.append(bozukSatirlar.getir(i)).append("\n");
        }
        return DosyaYoneticisi.ucuslariDosyayaKaydet(tumVeriler.toString());
    }

    // Yuklemede bicim dogrulamasi yapilmaz (eski kayitlar gorunmez olmasin);
    // ayristirilamayan satir silinmez, bozukSatirlar'da saklanir.
    public void dosyadanUcuslariYukle() {
        head = null;
        bozukSatirlar = new DinamikDizi<>();
        dosyaOkunamadi = false;
        bozukYolcuSatirlari = 0;

        String[] satirlar = DosyaYoneticisi.ucusSatirlariniOku();
        if (satirlar == null) {
            dosyaOkunamadi = true;
            System.err.println(dosyaHatasi());
            return;
        }

        for (String satir : satirlar) {
            if (satir.trim().isEmpty()) {
                continue;
            }
            UcusNode ucus = satirdanUcus(satir);
            if (ucus == null || ucusBul(ucus.ucusKodu) != null) {
                bozukSatirlar.ekle(satir);
                continue;
            }
            sonaEkle(ucus);
        }

        if (bozukSatirlar.boyut() > 0) {
            System.err.println("ucuslar.abg: " + bozukSatirlar.boyut()
                    + " satir okunamadi, dosyada aynen korunuyor.");
        }

        bozukYolcuSatirlari = DosyaYoneticisi.dosyadanYolculariYukle(this);
        if (bozukYolcuSatirlari > 0) {
            System.err.println("yolcular.abg: " + bozukYolcuSatirlari
                    + " satir yuklenemedi (bozuk veya cakisan), dosyada aynen korunuyor.");
        }
    }

    // Tam 9 alan, bos olmayan kod ve gecerli durum; degilse null
    private UcusNode satirdanUcus(String satir) {
        String[] veriler = satir.split(";");
        if (veriler.length != 9 || veriler[0].trim().isEmpty()) {
            return null;
        }

        // "zamaninda" gibi kucuk harfli durum da kurtarilir
        FlightStatus durum;
        try {
            durum = FlightStatus.valueOf(veriler[8].trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }

        UcusNode ucus = new UcusNode(
            veriler[0], veriler[1], veriler[2], veriler[3],
            veriler[4], veriler[5], veriler[6], veriler[7]
        );
        ucus.durum = durum;
        return ucus;
    }

    // yolcular.abg'de yuklenemeyen (alan sayisi bozuk, ayni koltuk/kimlik) satir sayisi
    public int bozukYolcuSatirSayisi() {
        return bozukYolcuSatirlari;
    }

    public int bozukSatirSayisi() {
        return bozukSatirlar.boyut();
    }

    // null = dosya sorunsuz
    public String dosyaHatasi() {
        if (!dosyaOkunamadi) {
            return null;
        }
        return "ucuslar.abg okunamadi (UTF-8 degil ya da erisilemiyor). Dosya korunuyor, degisiklik kaydedilmez.";
    }

    public UcusNode ucusBul(String ucusKodu) {
        UcusNode gecici = head;
        while (gecici != null) {
            if (gecici.ucusKodu.equals(ucusKodu)) {
                return gecici;
            }
            gecici = gecici.next;
        }
        return null;
    }

    // null = ertelenebilir
    public String saatErteleHatasi(String ucusKodu, String yeniKalkis, String yeniVaris) {
        UcusNode ucus = ucusBul(ucusKodu);
        if (ucus == null) {
            return "Ucus bulunamadi.";
        }
        if (ucus.durum == FlightStatus.IPTAL) {
            return "Iptal edilen ucus ertelenemez.";
        }
        if (ucus.durum == FlightStatus.INDI) {
            return "Inis yapmis ucus ertelenemez.";
        }
        if (UcusKurallari.saatNormalle(yeniKalkis) == null || UcusKurallari.saatNormalle(yeniVaris) == null) {
            return UcusKurallari.SAAT_HATASI;
        }
        return null;
    }

    public boolean saatErtele(String ucusKodu, String yeniKalkis, String yeniVaris) {
        if (saatErteleHatasi(ucusKodu, yeniKalkis, yeniVaris) != null) {
            return false;
        }
        UcusNode ucus = ucusBul(ucusKodu);
        ucus.kalkisSaati = UcusKurallari.saatNormalle(yeniKalkis);
        ucus.varisSaati = UcusKurallari.saatNormalle(yeniVaris);
        ucus.durum = FlightStatus.GECIKMELI;
        return ucuslariKaydet();
    }

    private String dosyaFormatinaCevir(UcusNode ucus) {
        return ucus.ucusKodu + ";" +
               ucus.ucakId + ";" +
               ucus.havayolu + ";" +
               ucus.kalkisYeri + ";" +
               ucus.varisYeri + ";" +
               ucus.tarih + ";" +
               ucus.kalkisSaati + ";" +
               ucus.varisSaati + ";" +
               ucus.durum.name();
    }

    public void rotayaGoreAra(String kalkis, String varis) {
        UcusNode gecici = head;
        boolean bulundu = false;

        while (gecici != null) {
            // Locale.ROOT: Turkce yerelde "I".toLowerCase() noktasiz i verir, "istanbul" bulunmazdi
            if (gecici.kalkisYeri.toLowerCase(Locale.ROOT).contains(kalkis.toLowerCase(Locale.ROOT)) &&
                gecici.varisYeri.toLowerCase(Locale.ROOT).contains(varis.toLowerCase(Locale.ROOT))) {
                System.out.println(gecici.ucusKodu + " - "
                        + gecici.kalkisYeri + " -> "
                        + gecici.varisYeri + " - "
                        + gecici.kalkisSaati);
                bulundu = true;
            }
            gecici = gecici.next;
        }

        if (!bulundu) {
            System.out.println("Bu rotaya ait ucus bulunamadi.");
        }
    }

    public UcusNode getHead() {
        return head;
    }
}
