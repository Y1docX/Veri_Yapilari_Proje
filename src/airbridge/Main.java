package airbridge;

import airbridge.datastructures.PistKuyrugu;
import airbridge.datastructures.PistVeDiziler;
import airbridge.datastructures.UcusAgaci;
import airbridge.datastructures.UcusBagliListe;
import airbridge.datastructures.UcusHashTable;
import airbridge.datastructures.YolcuBagliListe.EklemeSonucu;
import airbridge.model.FlightStatus;
import airbridge.model.KuyrukNode;
import airbridge.model.UcusNode;
import airbridge.model.YolcuNode;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Main {
    static Scanner input = new Scanner(System.in, girdiKarakterSeti());
    static PistVeDiziler kule = new PistVeDiziler(4);
    static PistKuyrugu pistKuyrugu = new PistKuyrugu();
    static UcusBagliListe ucusListesi = new UcusBagliListe();
    static UcusHashTable ucusHashTablosu = new UcusHashTable();

    // Girdi bitince (EOF) hicbir menu takilip kalmasin diye satirOku bunu firlatir, main yakalar
    static class GirdiBitti extends RuntimeException {
        GirdiBitti() {
            super("Girdi bitti");
        }
    }

    // Terminalin kodlamasi: stdin.encoding, yoksa native.encoding, o da yoksa/gecersizse UTF-8 (Turkce harfler bozulmasin)
    private static Charset girdiKarakterSeti() {
        String ad = System.getProperty("stdin.encoding");
        if (ad == null) {
            ad = System.getProperty("native.encoding");
        }
        if (ad == null) {
            return StandardCharsets.UTF_8;
        }
        try {
            return Charset.forName(ad);
        } catch (IllegalArgumentException e) {
            return StandardCharsets.UTF_8;
        }
    }

    // K4: tum okumalar buradan gecer
    private static String satirOku() {
        if (!input.hasNextLine()) {
            throw new GirdiBitti();
        }
        return input.nextLine();
    }

    // Y1: Sayi yerine harf girilince programin cokmesini engeller
    private static int sayiOku() {
        while (true) {
            String satir = satirOku().trim();
            try {
                return Integer.parseInt(satir);
            } catch (NumberFormatException e) {
                System.out.print("Lutfen gecerli bir sayi girin: ");
            }
        }
    }

    public static void main(String[] args) {
        DosyaYoneticisi.dosyalariKontrolEt();
        ucusListesi.dosyadanUcuslariYukle();
        hashTablosunuDoldur();
        kule.dosyadanYukle(PistVeDiziler.TANIM_DOSYASI);
        pistKuyrugu.dosyadanYukle(PistKuyrugu.KUYRUK_DOSYASI);
        // ucus dosyasi okunamadiysa liste bostur; kuyrugu "ucuslar yok" diye temizlemeyelim
        if (ucusListesi.dosyaHatasi() == null) {
            pistKuyrugu.gecersizleriCikar(ucusHashTablosu);
        }
        acilisUyarilari();

        try {
            menuDongusu();
        } catch (GirdiBitti e) {
            System.out.println("Girdi bitti, program kapatiliyor.");
        }
    }

    private static void acilisUyarilari() {
        // okunamayan dosya: uyari verilir, dosya korunur, degisiklik kaydedilmez
        String[] dosyaHatalari = {
            ucusListesi.dosyaHatasi(),
            kule.dosyaHatasi(),
            pistKuyrugu.dosyaHatasi(),
            DosyaYoneticisi.yolcuDosyaHatasi()
        };
        for (String hata : dosyaHatalari) {
            if (hata != null) {
                System.out.println("UYARI: " + hata);
            }
        }
        int bozuk = ucusListesi.bozukSatirSayisi() + kule.bozukSatirSayisi();
        if (bozuk > 0) {
            System.out.println("UYARI: " + bozuk + " satir okunamadi, silinmedi, dosyada korunuyor.");
        }
        int bozukYolcu = ucusListesi.bozukYolcuSatirSayisi();
        if (bozukYolcu > 0) {
            System.out.println("UYARI: " + bozukYolcu + " yolcu satiri yuklenemedi, silinmedi, dosyada korunuyor.");
        }
    }

    private static void menuDongusu() {
        int secim = -1;

        while (secim != 0) {
            System.out.println("\n--- AIRBRIDGE UCUS TAKIP SISTEMI ---");
            System.out.println("1 - Ucus Islemleri (Operasyon)");
            System.out.println("2 - Hava Trafik Kontrol Kulesi");
            System.out.println("3 - Yolcu Islemleri");
            System.out.println("4 - Sorgulama ve Siralama");
            System.out.println("0 - Cikis");
            System.out.print("Seciminiz: ");

            secim = sayiOku();

            switch (secim) {
                case 1:
                    ucusMenu();
                    break;
                case 2:
                    kuleMenu();
                    break;
                case 3:
                    yolcuMenu();
                    break;
                case 4:
                    sorgulamaMenu();
                    break;
                case 0:
                    System.out.println("Program sonlandirildi. Iyi ucuslar!");
                    break;
                default:
                    System.out.println("Hatali secim yaptiniz!");
            }
        }
    }

    // Once yazildigi gibi, bulunamazsa normallestirilmis (buyuk harf, bosluksuz) kodla arar: "tk100" -> TK100
    static UcusNode ucusAra(String girilen) {
        UcusNode bulunan = ucusListesi.ucusBul(girilen);
        if (bulunan != null) {
            return bulunan;
        }
        String kod = UcusKurallari.ucusKoduNormalle(girilen);
        return kod == null ? null : ucusListesi.ucusBul(kod);
    }

    // ucusAra ile ayni mantik, ama hash tablosunda (sorgulama menusu icin)
    private static UcusNode hashteAra(String girilen) {
        UcusNode bulunan = ucusHashTablosu.ara(girilen);
        if (bulunan != null) {
            return bulunan;
        }
        String kod = UcusKurallari.ucusKoduNormalle(girilen);
        return kod == null ? null : ucusHashTablosu.ara(kod);
    }

    // silinen veya iptal edilen ucus kuyrukta ve pistte kalmasin
    private static void kuyrukVePistiTemizle(String ucusKodu) {
        pistKuyrugu.kuyrukttanCikar(ucusKodu);
        kule.ucusPistiniBosalt(ucusKodu);
    }

    private static void hashTablosunuDoldur() {
        UcusNode gecici = ucusListesi.getHead();
        while (gecici != null) {
            ucusHashTablosu.ekle(gecici);
            gecici = gecici.next;
        }
    }

    public static void ucusMenu() {
        System.out.println("\n-- Ucus Operasyon Menusu --");
        System.out.println("1. Yeni Ucus Ekle");
        System.out.println("2. Ucus Sil");
        System.out.println("3. Ucus Durumu Guncelle (Rotar / Iptal)");
        System.out.println("4. Ucus Saati Ertele");
        System.out.println("5. Tum Ucuslari Listele");
        System.out.println("0. Geri Don");
        System.out.print("Secim: ");
        int altSecim = sayiOku();

        if (altSecim == 1) {
            System.out.print("Ucus Kodu (Orn: TK2026): ");
            String kod = satirOku().trim();
            String ucakId = listedenSec("Ucak ID", kule.getUcakIdleri());
            String havayolu = listedenSec("Havayolu", kule.getHavayollari());
            String kalkis = listedenSec("Kalkis Yeri", kule.getSehirler());
            String varis = listedenSec("Varis Yeri", kule.getSehirler());

            System.out.print("Tarih (GG.AA.YYYY): ");
            String tarih = satirOku().trim();
            System.out.print("Kalkis Saati (SS:DD): ");
            String kSaat = satirOku().trim();
            System.out.print("Varis Saati (SS:DD): ");
            String vSaat = satirOku().trim();

            UcusNode yeni = new UcusNode(kod, ucakId, havayolu, kalkis, varis, tarih, kSaat, vSaat);
            String hata = ucusListesi.ucusEkleHatasi(yeni);
            if (hata != null) {
                System.out.println("Hata: " + hata);
            } else if (ucusListesi.ucusEkle(yeni)) {
                ucusHashTablosu.ekle(yeni);
                // yeni tanimlar yalniz ucus gercekten eklenince kaydedilir
                kule.ucakIdEkle(ucakId);
                kule.havayoluEkle(havayolu);
                kule.sehirEkle(kalkis);
                kule.sehirEkle(varis);
                System.out.println("Ucus basariyla eklendi ve kaydedildi.");
            } else {
                System.out.println("Hata: Ucus dosyaya kaydedilemedi.");
            }

        } else if (altSecim == 2) {
            System.out.print("Silinecek Ucus Kodu: ");
            UcusNode silinecek = ucusAra(satirOku().trim());
            if (silinecek == null) {
                System.out.println("Bu kodla bir ucus bulunamadi.");
            } else {
                String silKod = silinecek.ucusKodu;
                if (ucusListesi.ucusSil(silKod)) {
                    ucusHashTablosu.sil(silKod);
                    kuyrukVePistiTemizle(silKod);
                    System.out.println("Ucus silindi.");
                } else {
                    System.out.println("Ucus silinemedi (dosya kaydedilemedi).");
                }
            }

        } else if (altSecim == 3) {
            System.out.print("Guncellenecek Ucus Kodu: ");
            UcusNode gunUcus = ucusAra(satirOku().trim());
            System.out.println("Yeni Durum: 1-ZAMANINDA, 2-GECIKMELI, 3-IPTAL, 4-HAVADA, 5-INDI");
            System.out.print("Secim: ");
            int dSecim = sayiOku();

            FlightStatus yeniDurum;
            switch (dSecim) {
                case 1: yeniDurum = FlightStatus.ZAMANINDA; break;
                case 2: yeniDurum = FlightStatus.GECIKMELI; break;
                case 3: yeniDurum = FlightStatus.IPTAL; break;
                case 4: yeniDurum = FlightStatus.HAVADA; break;
                case 5: yeniDurum = FlightStatus.INDI; break;
                default:
                    System.out.println("Hatali durum secimi! Islem iptal edildi.");
                    return;
            }

            if (gunUcus == null) {
                System.out.println("Ucus bulunamadi.");
            } else if (ucusListesi.durumGuncelle(gunUcus.ucusKodu, yeniDurum)) {
                if (yeniDurum == FlightStatus.IPTAL) {
                    kuyrukVePistiTemizle(gunUcus.ucusKodu);
                }
                System.out.println("Ucus durumu guncellendi.");
            } else {
                System.out.println("Ucus durumu kaydedilemedi.");
            }

        } else if (altSecim == 4) {
            System.out.print("Ertelenecek Ucus Kodu: ");
            UcusNode erteleUcus = ucusAra(satirOku().trim());
            System.out.print("Yeni Kalkis Saati: ");
            String yKalkis = satirOku().trim();
            System.out.print("Yeni Varis Saati: ");
            String yVaris = satirOku().trim();

            String erteleKod = erteleUcus == null ? "" : erteleUcus.ucusKodu;
            String erteleHata = ucusListesi.saatErteleHatasi(erteleKod, yKalkis, yVaris);
            if (erteleHata != null) {
                System.out.println("Hata: " + erteleHata);
            } else if (ucusListesi.saatErtele(erteleKod, yKalkis, yVaris)) {
                System.out.println("Ucus saati ertelendi ve durum GECIKMELI yapildi.");
            } else {
                System.out.println("Hata: Ucus dosyaya kaydedilemedi.");
            }

        } else if (altSecim == 5) {
            ucusListesi.ucuslariListele();
        }
    }

    public static String listedenSec(String baslik, String[] secenekler) {
        System.out.println(baslik + ":");
        for (int i = 0; i < secenekler.length; i++) {
            System.out.println((i + 1) + ") " + secenekler[i]);
        }
        System.out.println("0) Listede yok, yeni ekle");
        System.out.print("Secim: ");
        int secim = sayiOku();

        if (secim >= 1 && secim <= secenekler.length) {
            return secenekler[secim - 1];
        }

        System.out.print("Yeni " + baslik + ": ");
        return satirOku().trim();
    }

    public static void kuleMenu() {
        System.out.println("\n-- Hava Trafik Kontrol Kulesi --");
        System.out.println("1. Pist Durumlarini Goruntule");
        System.out.println("2. Pist Musaitlik Durumu Degistir");
        System.out.println("3. Pist Bekleme Sirasi (Queue)");
        System.out.println("4. Yeni Pist Ekle");
        System.out.println("5. Pist Sil");
        System.out.println("6. Siradaki Ucaga Otomatik Pist Ver");
        System.out.println("7. Tanimlar (Havayolu / Sehir / Ucak ID)");
        System.out.println("0. Geri Don");
        System.out.print("Secim: ");
        int altSecim = sayiOku();

        switch (altSecim) {
            case 1:
                kule.pistleriGoster();
                break;
            case 2:
                pistDurumuDegistir();
                break;
            case 3:
                pistKuyruguMenu();
                break;
            case 4:
                int yeniPistNo = kule.pistEkle();
                System.out.println("Pist-" + yeniPistNo + " eklendi. Toplam pist: " + kule.pistSayisi());
                break;
            case 5:
                pistSil();
                break;
            case 6:
                siradakineIzinVer();
                break;
            case 7:
                tanimMenu();
                break;
            default:
                break;
        }
    }

    public static void pistSil() {
        kule.pistleriGoster();
        System.out.print("Silinecek pist no: ");
        int pistNo = sayiOku();

        if (kule.pistSil(pistNo)) {
            System.out.println("Pist silindi. Toplam pist: " + kule.pistSayisi());
        } else {
            System.out.println("Silinemedi (pist yok veya uzerinde ucak var).");
        }
    }

    public static void siradakineIzinVer() {
        KuyrukNode siradaki = pistKuyrugu.siradakiUcus();
        int pistNo = kule.siradakineIzinVer(pistKuyrugu);

        if (pistNo == -1) {
            System.out.println("Izin verilemedi: " + izinVerilemediNedeni(siradaki));
            return;
        }

        System.out.println(siradaki.ucusKodu + " ucusuna Pist-" + pistNo
                + " verildi (" + siradaki.islemTipi + ").");
    }

    // -1 donunce nedeni ayirir; bastaki ucak pistteyse kuyruktan cikarilmaz, yalniz nedeni soylenir
    private static String izinVerilemediNedeni(KuyrukNode siradaki) {
        if (siradaki == null) {
            return "kuyruk bos.";
        }
        int mevcutPist = kule.ucusunPistNo(siradaki.ucusKodu);
        if (mevcutPist != -1) {
            return siradaki.ucusKodu + " zaten Pist-" + mevcutPist + " uzerinde (kuyrukta bekliyor, once pisti bosaltin).";
        }
        if (kule.bosPistBul() == -1) {
            return "musait pist yok.";
        }
        return siradaki.ucusKodu + " icin pist atanamadi.";
    }

    public static void tanimMenu() {
        System.out.println("\n-- Tanimlar --");
        System.out.println("1. Havayolu Ekle");
        System.out.println("2. Sehir Ekle");
        System.out.println("3. Ucak ID Ekle");
        System.out.println("4. Tum Tanimlari Listele");
        System.out.println("0. Geri Don");
        System.out.print("Secim: ");
        int secim = sayiOku();

        if (secim == 4) {
            kule.havayollariniGoster();
            kule.sehirleriGoster();
            kule.ucakIdleriniGoster();
            return;
        }

        if (secim < 1 || secim > 3) {
            return;
        }

        System.out.print("Yeni deger: ");
        String deger = satirOku().trim();

        boolean eklendi;
        if (secim == 1) {
            eklendi = kule.havayoluEkle(deger);
        } else if (secim == 2) {
            eklendi = kule.sehirEkle(deger);
        } else {
            eklendi = kule.ucakIdEkle(deger);
        }

        if (eklendi) {
            System.out.println("Eklendi.");
        } else {
            System.out.println("Eklenemedi (bos veya zaten var).");
        }
    }

    public static void pistKuyruguMenu() {
        System.out.println("\n-- Pist Bekleme Sirasi (Queue) --");
        System.out.println("1. Siraya Ucus Ekle (Kalkis / Inis)");
        System.out.println("2. Siradaki Ucusa Izin Ver (Siradan Cikar)");
        System.out.println("3. Siradaki Ilk Ucusu Gor (Peek)");
        System.out.println("4. Bekleyen Tum Ucuslari Listele");
        System.out.println("0. Geri Don");
        System.out.print("Secim: ");
        int secim = sayiOku();

        if (secim == 1) {
            System.out.print("Ucus Kodu: ");
            String girilenKod = satirOku().trim();
            System.out.print("Islem Tipi (1-KALKIS, 2-INIS): ");
            int tipSecim = sayiOku();

            String islemTipi = (tipSecim == 2) ? "INIS" : "KALKIS";
            UcusNode ucus = ucusAra(girilenKod);
            int pistteki = ucus == null ? -1 : kule.ucusunPistNo(ucus.ucusKodu);
            if (ucus == null) {
                System.out.println("Ucus bulunamadi: " + girilenKod);
            } else if (ucus.durum == FlightStatus.IPTAL) {
                System.out.println("Iptal edilmis ucus kuyruga eklenemez: " + ucus.ucusKodu);
            } else if (ucus.ucusKodu.equalsIgnoreCase("YOK")) {
                // pist dosyasinda "YOK" bos pist demek, bu kodla ucak kuyrukta/pistte karisirdi
                System.out.println("'YOK' kodlu ucus kuyruga alinamaz: pistte 'YOK' bos pist anlamina gelir.");
            } else if (pistteki != -1) {
                System.out.println(ucus.ucusKodu + " zaten Pist-" + pistteki + " uzerinde.");
            } else if (pistKuyrugu.sirayaEkle(ucus.ucusKodu, islemTipi)) {
                System.out.println(ucus.ucusKodu + " kuyruga eklendi (" + islemTipi + ").");
            } else {
                System.out.println(ucus.ucusKodu + " zaten kuyrukta.");
            }

        } else if (secim == 2) {
            KuyrukNode cikan = pistKuyrugu.siradanCikar();
            if (cikan != null) {
                System.out.println("Izin verildi: " + cikan.ucusKodu + " (" + cikan.islemTipi + ")");
            } else {
                System.out.println("Kuyruk bos, bekleyen ucus yok.");
            }

        } else if (secim == 3) {
            KuyrukNode ilk = pistKuyrugu.siradakiUcus();
            if (ilk != null) {
                System.out.println("Siradaki ilk ucus: " + ilk.ucusKodu + " | Islem: " + ilk.islemTipi);
            } else {
                System.out.println("Kuyruk bos.");
            }

        } else if (secim == 4) {
            pistKuyrugu.sirayiGoster();
        }
    }

    public static void pistDurumuDegistir() {
        kule.pistleriGoster();
        System.out.print("Pist no: ");
        int pistNo = sayiOku();

        System.out.println("1 - Musait | 2 - Dolu | 3 - Bakimda");
        System.out.print("Yeni durum: ");
        int durumSecim = sayiOku();

        boolean basarili;
        if (durumSecim == 1) {
            basarili = kule.pistDurumuDegistir(pistNo, true, "YOK");
        } else if (durumSecim == 2) {
            System.out.print("Pistteki ucus kodu: ");
            UcusNode ucus = ucusAra(satirOku().trim());
            if (ucus == null) {
                System.out.println("Ucus bulunamadi, pist dolu yapilmadi.");
                return;
            }
            if (ucus.durum == FlightStatus.IPTAL) {
                System.out.println("Iptal edilmis ucus piste yazilamaz: " + ucus.ucusKodu);
                return;
            }
            int mevcutPist = kule.ucusunPistNo(ucus.ucusKodu);
            if (mevcutPist != -1) {
                System.out.println(ucus.ucusKodu + " zaten Pist-" + mevcutPist + " uzerinde.");
                return;
            }
            basarili = kule.pistDurumuDegistir(pistNo, false, ucus.ucusKodu);
            if (basarili) {
                // piste yazilan ucak kuyrukta da beklemesin, yoksa kuyrugun basinda takili kalir
                pistKuyrugu.kuyrukttanCikar(ucus.ucusKodu);
            }
        } else if (durumSecim == 3) {
            basarili = kule.pistiBakimaAl(pistNo);
        } else {
            System.out.println("Hatali secim yaptiniz!");
            return;
        }

        if (basarili) {
            System.out.println("Pist durumu guncellendi.");
        } else {
            System.out.println("Islem yapilamadi. Olasi nedenler:");
            System.out.println("- Boyle bir pist yok");
            System.out.println("- Pist bakimda (once Musait yapin)");
            System.out.println("- Pist zaten dolu (once Musait yapin)");
        }
    }

    public static void yolcuMenu() {
        System.out.println("\n-- Yolcu Islemleri --");
        System.out.println("1. Ucusa Yolcu Kaydet");
        System.out.println("2. Yolcu Kaydi Sil");
        System.out.println("3. Yolcu Ara (TC / Bilet No)");
        System.out.println("4. Ucusun Yolcu Listesini Yazdir");
        System.out.println("5. Ucustaki Toplam Yolcu Sayisi");
        System.out.println("0. Geri Don");
        System.out.print("Secim: ");
        int altSecim = sayiOku();

        if (altSecim == 0) {
            return;
        }

        if (altSecim < 1 || altSecim > 5) {
            System.out.println("Hatali secim yaptiniz!");
            return;
        }

        System.out.print("Islem yapilacak Ucus Kodu: ");
        String girilenKod = satirOku().trim();
        UcusNode ucus = ucusAra(girilenKod);

        if (ucus == null) {
            System.out.println("Ucus bulunamadi: " + girilenKod);
            return;
        }
        String ucusKodu = ucus.ucusKodu;

        if (altSecim == 1) {
            System.out.print("Yolcu TC/Pasaport No: ");
            String tc = satirOku().trim();
            System.out.print("Ad Soyad: ");
            String ad = satirOku().trim();
            System.out.print("Bilet No: ");
            String bilet = satirOku().trim();
            System.out.print("Koltuk No: ");
            String koltuk = satirOku().trim();

            EklemeSonucu sonuc = ucus.yolcular.yolcuEkleDetayli(tc, ad, bilet, koltuk, ucusKodu);
            if (sonuc == EklemeSonucu.BASARILI) {
                System.out.println(sonuc.getMesaj());
            } else {
                System.out.println("Hata: " + sonuc.getMesaj());
            }

        } else if (altSecim == 2) {
            System.out.print("Silinecek Yolcunun TC veya Bilet No: ");
            String aranan = satirOku().trim();
            if (ucus.yolcular.yolcuSil(aranan)) {
                System.out.println("Yolcu kaydi silindi.");
            } else {
                System.out.println("Yolcu bulunamadi.");
            }

        } else if (altSecim == 3) {
            System.out.print("Aranacak TC veya Bilet No: ");
            String aranan = satirOku().trim();
            YolcuNode bulunan = ucus.yolcular.yolcuAra(aranan);
            if (bulunan != null) {
                System.out.println("Yolcu Bulundu: " + bulunan.adSoyad
                        + " | Koltuk: " + bulunan.koltukNo
                        + " | Ucus: " + bulunan.ucusKodu);
            } else {
                System.out.println("Yolcu bulunamadi.");
            }

        } else if (altSecim == 4) {
            ucus.yolcular.yolculariGoster();

        } else if (altSecim == 5) {
            System.out.println(ucusKodu + " ucusundaki toplam yolcu sayisi: " + ucus.yolcular.yolcuSayisi());
        }
    }

    public static void sorgulamaMenu() {
        System.out.println("\n-- Ucus Sorgulama ve Siralama --");
        System.out.println("1. Ucus Kodu ile Hizli Ara (Hash Table)");
        System.out.println("2. Kalkis - Varis Yerine Gore Ara");
        System.out.println("3. Kalkis Saatine Gore Sirala (BST)");
        System.out.println("0. Geri Don");
        System.out.print("Secim: ");
        int altSecim = sayiOku();

        switch (altSecim) {
            case 1:
                System.out.print("Aranacak Ucus Kodu: ");
                String kod = satirOku().trim();
                UcusNode bulunan = hashteAra(kod);
                if (bulunan != null) {
                    System.out.println("\nUcus Bulundu (Hash Table):");
                    System.out.println("Kod: " + bulunan.ucusKodu
                            + " | Havayolu: " + bulunan.havayolu
                            + " | Rota: " + bulunan.kalkisYeri + " -> " + bulunan.varisYeri
                            + " | Tarih: " + bulunan.tarih
                            + " | Saat: " + bulunan.kalkisSaati + " - " + bulunan.varisSaati
                            + " | Durum: " + bulunan.durum.getLabel());
                } else {
                    System.out.println("Bu koda ait ucus bulunamadi.");
                }
                break;
            case 2:
                System.out.print("Kalkis Yeri: ");
                String kalkis = satirOku().trim();
                System.out.print("Varis Yeri: ");
                String varis = satirOku().trim();
                ucusListesi.rotayaGoreAra(kalkis, varis);
                break;
            case 3:
                UcusNode gecici = ucusListesi.getHead();
                if (gecici == null) {
                    System.out.println("Siralanacak ucus bulunamadi.");
                    break;
                }
                UcusAgaci agac = new UcusAgaci();
                while (gecici != null) {
                    agac.ekle(gecici);
                    gecici = gecici.next;
                }
                System.out.println("\n-- Kalkis Saatine Gore Sirali Ucuslar (BST) --");
                agac.saateGoreSirala();
                break;
            default:
                break;
        }
    }
}