package airbridge;

import airbridge.datastructures.StaticArraysAndRunways;
import airbridge.model.RunwayStatus;

import java.util.Scanner;

public class Main {
    static Scanner input = new Scanner(System.in);
    static StaticArraysAndRunways pistler = new StaticArraysAndRunways(4);

    public static void main(String[] args) {
        // Program basladiginda ucuslar.abg ve yolcular.abg dosyalarini kontrol et/olustur
        DosyaYoneticisi.dosyalariKontrolEt();

        int secim = -1;

        while (secim != 0) {
            System.out.println("\n--- AIRBRIDGE UCUS TAKIP SISTEMI ---");
            System.out.println("1 - Ucus Islemleri (Operasyon)");
            System.out.println("2 - Hava Trafik Kontrol Kulesi");
            System.out.println("3 - Yolcu Islemleri");
            System.out.println("4 - Sorgulama ve Siralama");
            System.out.println("0 - Cikis");
            System.out.print("Seciminiz: ");

            secim = input.nextInt();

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

    public static void ucusMenu() {
        System.out.println("\n-- Ucus Operasyon Menusu --");
        System.out.println("1. Yeni Ucus Ekle");
        System.out.println("2. Ucus Sil");
        System.out.println("3. Ucus Durumu Guncelle (Rotar / Iptal)");
        System.out.println("4. Tum Ucuslari Listele");
        System.out.println("0. Geri Don");
        System.out.print("Secim: ");
        int altSecim = input.nextInt();

        if (altSecim == 1) {
            System.out.println("Ucus ekleme islemi yapilacak...");
        } else if (altSecim == 2) {
            System.out.println("Ucus silme islemi yapilacak...");
        } else if (altSecim == 3) {
            System.out.println("Durum guncelleme yapilacak...");
        } else if (altSecim == 4) {
            System.out.println("Listeleme yapilacak...");
        }
    }

    public static void kuleMenu() {
        System.out.println("\n-- Hava Trafik Kontrol Kulesi --");
        System.out.println("1. Pist Durumlarini Goruntule");
        System.out.println("2. Pist Musaitlik Durumu Degistir");
        System.out.println("3. Pist Bekleme Sirasi (Queue)");
        System.out.println("0. Geri Don");
        System.out.print("Secim: ");
        int altSecim = input.nextInt();

        switch (altSecim) {
            case 1:
                pistler.displayRunways();
                break;
            case 2:
                pistDurumuDegistir();
                break;
            case 3:
                break;
            default:
                break;
        }
    }

    // kule gorevlisinden pist no ve yeni durumu alip pisti gunceller
    public static void pistDurumuDegistir() {
        pistler.displayRunways();
        System.out.print("Pist no: ");
        int pistNo = input.nextInt();

        System.out.println("1 - Musait | 2 - Dolu | 3 - Bakimda");
        System.out.print("Yeni durum: ");
        int durumSecim = input.nextInt();

        RunwayStatus yeniDurum;
        String ucusKodu = "YOK";
        if (durumSecim == 1) {
            yeniDurum = RunwayStatus.MUSAIT;
        } else if (durumSecim == 2) {
            yeniDurum = RunwayStatus.DOLU;
            System.out.print("Pistteki ucus kodu: ");
            ucusKodu = input.next();
        } else if (durumSecim == 3) {
            yeniDurum = RunwayStatus.BAKIMDA;
        } else {
            System.out.println("Hatali secim yaptiniz!");
            return;
        }

        if (pistler.updateRunwayStatus(pistNo, yeniDurum, ucusKodu)) {
            System.out.println("Pist durumu guncellendi.");
        } else {
            System.out.println("Islem yapilamadi (pist yok veya bakimdaki pist dolu yapilamaz).");
        }
    }

    public static void yolcuMenu() {
        System.out.println("\n-- Yolcu Islemleri --");
        System.out.println("1. Ucusa Yolcu Kaydet");
        System.out.println("2. Yolcu Kaydi Sil");
        System.out.println("3. Ucusun Yolcu Listesini Yazdir");
        System.out.println("0. Geri Don");
        System.out.print("Secim: ");
        int altSecim = input.nextInt();

        if (altSecim == 1) {
            // Yolcu eklenecek
        } else if (altSecim == 2) {
            // Yolcu silinecek
        } else if (altSecim == 3) {
            // Listeleme
        }
    }

    public static void sorgulamaMenu() {
        System.out.println("\n-- Ucus Sorgulama ve Siralama --");
        System.out.println("1. Ucus Kodu veya Ucak ID ile Ara (Hash Table)");
        System.out.println("2. Kalkis - Varis Yerine Gore Ara");
        System.out.println("3. Kalkis Saatine Gore Sirala (Tree)");
        System.out.println("0. Geri Don");
        System.out.print("Secim: ");
        int altSecim = input.nextInt();

        switch (altSecim) {
            case 1:
                break;
            case 2:
                break;
            case 3:
                break;
            default:
                break;
        }
    }
}