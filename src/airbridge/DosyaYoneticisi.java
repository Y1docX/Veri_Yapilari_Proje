package airbridge;

import airbridge.datastructures.UcusBagliListe;
import airbridge.model.UcusNode;
import airbridge.model.YolcuNode;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class DosyaYoneticisi {

    // Projemize ozel dosya uzantisi: .abg (AirBridge)
    private static final String UCUS_DOSYASI = "ucuslar.abg";
    private static final String YOLCU_DOSYASI = "yolcular.abg";

    // Program ilk acildiginda .abg dosyasi yoksa olusturur
    public static void dosyalariKontrolEt() {
        try {
            File f1 = new File(UCUS_DOSYASI);
            if (!f1.exists()) {
                f1.createNewFile();
            }
            File f2 = new File(YOLCU_DOSYASI);
            if (!f2.exists()) {
                f2.createNewFile();
            }
        } catch (IOException e) {
            System.out.println("Dosya olusturma hatasi: " + e.getMessage());
        }
    }

    // Dosyaya yeni bir kayit eklemek icin (true parametresi silmeden altina eklemesini saglar)
    public static void dosyayaSatirYaz(String dosyaAdi, String satir) {
        try {
            FileWriter fw = new FileWriter(dosyaAdi, true);
            BufferedWriter bw = new BufferedWriter(fw);
            bw.write(satir);
            bw.newLine();
            bw.close();
        } catch (IOException e) {
            System.out.println("Dosyaya yazarken hata olustu: " + e.getMessage());
        }
    }

    // Dosyadaki tum verileri satir satir okuyup ekrana basmak icin
    public static void dosyayiOku(String dosyaAdi) {
        try {
            FileReader fr = new FileReader(dosyaAdi);
            BufferedReader br = new BufferedReader(fr);
            String okunanSatir = br.readLine();
            while (okunanSatir != null) {
                System.out.println(okunanSatir);
                okunanSatir = br.readLine();
            }
            br.close();
        } catch (IOException e) {
            System.out.println("Dosya okuma hatasi: " + e.getMessage());
        }
    }

    // Dosyanin icini sifirlayip guncel veriyi bastan yazmak icin (silme/guncelleme sonrasi)
    public static void dosyayiYenidenYaz(String dosyaAdi, String tumIcerik) {
        guvenliYaz(Path.of(dosyaAdi), tumIcerik);
    }

    // Tum ucus kaydi tek atomik yazma; false = dosya yazilamadi, eski hali duruyor
    public static boolean ucuslariDosyayaKaydet(String tumVeriler) {
        return guvenliYaz(ucusDosyasi, tumVeriler);
    }

    // Dosyalar her zaman UTF-8 okunup yazilir (ExcelAktarici da UTF-8 okuyor),
    // boylece Turkce isimler isletim sisteminden bagimsiz olarak bozulmaz
    private static Path ucusDosyasi = Path.of(UCUS_DOSYASI);
    private static Path yolcuDosyasi = Path.of(YOLCU_DOSYASI);

    // yolcular.abg son yuklemede okunamadiysa true: uzerine hic yazilmaz, arayuz uyari gosterir
    private static boolean yolcuDosyasiOkunamadi = false;

    // Testlerin gercek ucuslar.abg yerine gecici bir dosya kullanabilmesi icin
    static void ucusDosyasiniDegistir(Path yeniYol) {
        ucusDosyasi = yeniYol;
    }

    // Testlerin gercek yolcular.abg yerine gecici bir dosya kullanabilmesi icin
    static void yolcuDosyasiniDegistir(Path yeniYol) {
        yolcuDosyasi = yeniYol;
        yolcuDosyasiOkunamadi = false; // yeni dosya henuz okunmadi
    }

    // null = yolcular.abg sorunsuz (UcusBagliListe.dosyaHatasi ile ayni kalip)
    public static String yolcuDosyaHatasi() {
        if (!yolcuDosyasiOkunamadi) {
            return null;
        }
        return YOLCU_DOSYASI + " okunamadi (UTF-8 degil ya da erisilemiyor). Dosya korunuyor, degisiklik kaydedilmez.";
    }

    // ucuslar.abg satirlari: dosya yoksa bos dizi, okunamazsa (UTF-8 degil, erisim yok) null
    public static String[] ucusSatirlariniOku() {
        try {
            return satirlariOku(ucusDosyasi);
        } catch (IOException e) {
            System.err.println("Ucus dosyasi okunamadi: " + ucusDosyasi + " (" + e + ")");
            return null;
        }
    }

    // Once gecici dosyaya yazar, sonra tek hamlede yerine koyar: yarim yazilmis dosya kalmaz
    private static boolean guvenliYaz(Path dosya, String icerik) {
        Path gecici = dosya.resolveSibling(dosya.getFileName() + ".tmp");
        try {
            Files.writeString(gecici, icerik, StandardCharsets.UTF_8);
            try {
                Files.move(gecici, dosya, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(gecici, dosya, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException e) {
            System.err.println("Dosya yazilamadi: " + dosya + " (" + e.getMessage() + ")");
            try {
                Files.deleteIfExists(gecici);
            } catch (IOException silinemedi) {
                System.err.println("Gecici dosya silinemedi: " + gecici);
            }
            return false;
        }
    }

    // Kati UTF-8 okur (gecersiz bayt -> IOException), bastaki BOM'u ve satir sonu \r'lerini atar.
    // Dosya yoksa bos dizi. Tum dosya once okunur; okuma bitmeden yazma yapilmaz.
    private static String[] satirlariOku(Path dosya) throws IOException {
        if (Files.notExists(dosya)) {
            return new String[0];
        }
        String icerik = Files.readString(dosya, StandardCharsets.UTF_8);
        if (icerik.startsWith("﻿")) {
            icerik = icerik.substring(1);
        }
        if (icerik.isEmpty()) {
            return new String[0];
        }
        String[] satirlar = icerik.split("\n");
        for (int i = 0; i < satirlar.length; i++) {
            if (satirlar[i].endsWith("\r")) {
                satirlar[i] = satirlar[i].substring(0, satirlar[i].length() - 1);
            }
        }
        return satirlar;
    }

    // Yolcuyu yolcular.abg formatina cevirir: tc;adSoyad;biletNo;koltukNo;ucusKodu
    private static String yolcuSatiri(YolcuNode yolcu) {
        return String.join(";", yolcu.tcNo, yolcu.adSoyad, yolcu.biletNo, yolcu.koltukNo, yolcu.ucusKodu);
    }

    // Yeni kaydedilen yolcuyu yolcular.abg dosyasinin sonuna ekler; false = yazilamadi.
    // Dosya bastan yazildigi icin son satirda \n eksik olsa da satirlar yapismaz.
    public static boolean yolcuyuDosyayaEkle(YolcuNode yolcu) {
        if (yolcuDosyasiOkunamadi) {
            return false;
        }
        try {
            String[] satirlar = satirlariOku(yolcuDosyasi);
            StringBuilder icerik = new StringBuilder();
            for (String satir : satirlar) {
                if (!satir.isBlank()) {
                    icerik.append(satir).append('\n');
                }
            }
            icerik.append(yolcuSatiri(yolcu)).append('\n');
            return guvenliYaz(yolcuDosyasi, icerik.toString());
        } catch (IOException e) {
            // okunamayan dosyanin uzerine yazmiyoruz, eski hali korunur
            System.err.println("Yolcu dosyasina yazilamadi: " + yolcuDosyasi + " (" + e + ")");
            return false;
        }
    }

    // yolcular.abg'deki her yolcuyu ucus koduna gore ilgili ucusun yolcu listesine yukler.
    // Dosyaya hic yazmaz: ucusu bulunamayan (yetim) satirlar dosyada kalir.
    // Doner: yuklenemeyen (alan sayisi bozuk ya da koltuk/kimlik cakisan) satir sayisi; bu satirlar dosyada aynen durur.
    public static int dosyadanYolculariYukle(UcusBagliListe ucusListesi) {
        yolcuDosyasiOkunamadi = false;
        String[] satirlar;
        try {
            satirlar = satirlariOku(yolcuDosyasi);
        } catch (IOException e) {
            yolcuDosyasiOkunamadi = true;
            System.err.println("Yolcu dosyasi okunamadi: " + yolcuDosyasi + " (" + e + ")");
            return 0;
        }
        int yuklenemeyen = 0;
        for (String satir : satirlar) {
            if (satir.isBlank()) {
                continue;
            }
            String[] veriler = satir.split(";", -1);
            if (veriler.length != 5) {
                yuklenemeyen++; // bozuk satir
                continue;
            }
            UcusNode ucus = ucusListesi.ucusBul(veriler[4]);
            // ucusu olmayan yolcu baglanmaz; ucus satiri duzeltilince yeniden gelir (bozuk sayilmaz)
            if (ucus == null) {
                continue;
            }
            if (!ucus.yolcular.dosyadanYolcuEkle(veriler[0], veriler[1], veriler[2], veriler[3], veriler[4])) {
                yuklenemeyen++; // ayni koltuk veya kimlik: gorunmez ama dosyada korunur
            }
        }
        return yuklenemeyen;
    }

    // Silinen yolcunun satirini yolcular.abg dosyasindan kaldirir.
    // Yalniz yolcunun kendi satiri (5 alan birebir, ilk kopya) silinir: ayni ucus+koltukta
    // yuklenmemis (gizli) bir satir varsa o dosyada kalir.
    public static void yolcuyuDosyadanSil(YolcuNode yolcu) {
        yolcuSatirlariniTemizle(yolcu.ucusKodu, yolcuSatiri(yolcu));
    }

    // Ucus silindiginde o ucusa ait tum yolcu satirlarini kaldirir
    public static void ucusunYolculariniDosyadanSil(String ucusKodu) {
        yolcuSatirlariniTemizle(ucusKodu, null);
    }

    // tekSatir null ise o ucusa ait tum yolcu satirlari silinir, degilse yalniz bu satirin ilk kopyasi.
    // Eslesmeyen her satir (bozuk olanlar dahil) korunur, yalniz bos satirlar atilir.
    private static void yolcuSatirlariniTemizle(String ucusKodu, String tekSatir) {
        if (yolcuDosyasiOkunamadi) {
            return; // acilista okunamayan dosyaya hic yazilmaz
        }
        String[] satirlar;
        try {
            satirlar = satirlariOku(yolcuDosyasi);
        } catch (IOException e) {
            // okuma basarisizsa yazmaya hic gelinmez, dosya bosaltilmamis olur
            System.err.println("Yolcu dosyasi okunamadi: " + yolcuDosyasi + " (" + e + ")");
            return;
        }
        StringBuilder kalanSatirlar = new StringBuilder();
        boolean tekSatirSilindi = false;
        for (String satir : satirlar) {
            if (satir.isBlank()) {
                continue;
            }
            if (tekSatir == null && ucusunSatiriMi(satir, ucusKodu)) {
                continue;
            }
            if (tekSatir != null && !tekSatirSilindi && satir.equals(tekSatir)) {
                tekSatirSilindi = true;
                continue;
            }
            kalanSatirlar.append(satir).append('\n');
        }
        guvenliYaz(yolcuDosyasi, kalanSatirlar.toString());
    }

    private static boolean ucusunSatiriMi(String satir, String ucusKodu) {
        String[] veriler = satir.split(";", -1);
        return veriler.length == 5 && veriler[4].equals(ucusKodu);
    }
}