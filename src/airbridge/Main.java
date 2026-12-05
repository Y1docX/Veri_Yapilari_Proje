package airbridge;

import airbridge.datastructures.PistKuyrugu;
import airbridge.datastructures.PistVeDiziler;
import airbridge.datastructures.UcusAgaci;
import airbridge.datastructures.UcusBagliListe;
import airbridge.datastructures.UcusHashTable;
import airbridge.model.FlightStatus;
import airbridge.model.KuyrukNode;
import airbridge.model.UcusNode;
import airbridge.model.YolcuNode;
import java.util.Scanner;

public class Main {
    static Scanner input = new Scanner(System.in);
    static PistVeDiziler kule = new PistVeDiziler(4);
    static PistKuyrugu pistKuyrugu = new PistKuyrugu();
    static UcusBagliListe ucusListesi = new UcusBagliListe();
    static UcusHashTable ucusHashTablosu = new UcusHashTable();

    // Y1: Sayi yerine harf girilince programin cokmesini engeller
    private static int sayiOku() {
        while (true) {
            String satir = input.nextLine().trim();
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
            String kod = input.nextLine().trim();
            String ucakId = listedenSec("Ucak ID", kule.getUcakIdleri());
            String havayolu = listedenSec("Havayolu", kule.getHavayollari());
            String kalkis = listedenSec("Kalkis Yeri", kule.getSehirler());
            String varis = listedenSec("Varis Yeri", kule.getSehirler());

            kule.ucakIdEkle(ucakId);
            kule.havayoluEkle(havayolu);
            kule.sehirEkle(kalkis);
            kule.sehirEkle(varis);

            System.out.print("Tarih (GG.AA.YYYY): ");
            String tarih = input.nextLine().trim();
            System.out.print("Kalkis Saati (SS:DD): ");
            String kSaat = input.nextLine().trim();
            System.out.print("Varis Saati (SS:DD): ");
            String vSaat = input.nextLine().trim();

            UcusNode yeni = new UcusNode(kod, ucakId, havayolu, kalkis, varis, tarih, kSaat, vSaat);
            if (ucusListesi.ucusEkle(yeni)) {
                ucusHashTablosu.ekle(yeni);
                System.out.println("Ucus basariyla eklendi ve kaydedildi.");
            } else {
                System.out.println("Hata: Ucus eklenemedi (ayni ucus kodu mevcut, bos alan veya ';' karakteri var).");
            }

        } else if (altSecim == 2) {
            System.out.print("Silinecek Ucus Kodu: ");
            String silKod = input.nextLine().trim();
            if (ucusListesi.ucusSil(silKod)) {
                ucusHashTablosu.sil(silKod);
                System.out.println("Ucus silindi.");
            } else {
                System.out.println("Bu kodla bir ucus bulunamadi.");
            }

        } else if (altSecim == 3) {
            System.out.print("Guncellenecek Ucus Kodu: ");
            String gunKod = input.nextLine().trim();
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

            if (ucusListesi.durumGuncelle(gunKod, yeniDurum)) {
                System.out.println("Ucus durumu guncellendi.");
            } else {
                System.out.println("Ucus bulunamadi.");
            }

        } else if (altSecim == 4) {
            System.out.print("Ertelenecek Ucus Kodu: ");
            String erteleKod = input.nextLine().trim();
            System.out.print("Yeni Kalkis Saati: ");
            String yKalkis = input.nextLine().trim();
            System.out.print("Yeni Varis Saati: ");
            String yVaris = input.nextLine().trim();

            if (ucusListesi.saatErtele(erteleKod, yKalkis, yVaris)) {
                System.out.println("Ucus saati ertelendi ve durum GECIKMELI yapildi.");
            } else {
                System.out.println("Ucus bulunamadi veya gecersiz saat girildi.");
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
        return input.nextLine().trim();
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
            System.out.println("Izin verilemedi (kuyruk bos veya musait pist yok).");
            return;
        }

        System.out.println(siradaki.ucusKodu + " ucusuna Pist-" + pistNo
                + " verildi (" + siradaki.islemTipi + ").");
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
        String deger = input.nextLine().trim();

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
            String ucusKodu = input.nextLine().trim();
            System.out.print("Islem Tipi (1-KALKIS, 2-INIS): ");
            int tipSecim = sayiOku();

            String islemTipi = (tipSecim == 2) ? "INIS" : "KALKIS";
            pistKuyrugu.sirayaEkle(ucusKodu, islemTipi);
            System.out.println(ucusKodu + " kuyruga eklendi (" + islemTipi + ").");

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
            String ucusKodu = input.nextLine().trim();
            basarili = kule.pistDurumuDegistir(pistNo, false, ucusKodu);
        } else if (durumSecim == 3) {
            basarili = kule.pistiBakimaAl(pistNo);
        } else {
            System.out.println("Hatali secim yaptiniz!");
            return;
        }

        if (basarili) {
            System.out.println("Pist durumu guncellendi.");
        } else {
            System.out.println("Islem yapilamadi (pist yok veya bakimdaki pist dolu yapilamaz).");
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
        String ucusKodu = input.nextLine().trim();
        UcusNode ucus = ucusListesi.ucusBul(ucusKodu);

        if (ucus == null) {
            System.out.println("Ucus bulunamadi: " + ucusKodu);
            return;
        }

        if (altSecim == 1) {
            System.out.print("Yolcu TC/Pasaport No: ");
            String tc = input.nextLine().trim();
            System.out.print("Ad Soyad: ");
            String ad = input.nextLine().trim();
            System.out.print("Bilet No: ");
            String bilet = input.nextLine().trim();
            System.out.print("Koltuk No: ");
            String koltuk = input.nextLine().trim();

            if (tc.contains(";") || ad.contains(";") || bilet.contains(";") || koltuk.contains(";")) {
                System.out.println("Hata: Alanlarda ';' karakteri kullanilamaz!");
                return;
            }

            if (ucus.yolcular.yolcuEkle(tc, ad, bilet, koltuk, ucusKodu)) {
                System.out.println("Yolcu kaydi olusturuldu.");
            } else {
                System.out.println("Hata: " + koltuk + " numarali koltuk bu ucusta zaten dolu!");
            }

        } else if (altSecim == 2) {
            System.out.print("Silinecek Yolcunun TC veya Bilet No: ");
            String aranan = input.nextLine().trim();
            if (ucus.yolcular.yolcuSil(aranan)) {
                System.out.println("Yolcu kaydi silindi.");
            } else {
                System.out.println("Yolcu bulunamadi.");
            }

        } else if (altSecim == 3) {
            System.out.print("Aranacak TC veya Bilet No: ");
            String aranan = input.nextLine().trim();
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
                String kod = input.nextLine().trim();
                UcusNode bulunan = ucusHashTablosu.ara(kod);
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
                String kalkis = input.nextLine().trim();
                System.out.print("Varis Yeri: ");
                String varis = input.nextLine().trim();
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