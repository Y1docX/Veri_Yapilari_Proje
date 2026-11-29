package airbridge;

import airbridge.model.YolcuNode;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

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
        try {
            FileWriter fw = new FileWriter(dosyaAdi, false);
            BufferedWriter bw = new BufferedWriter(fw);
            bw.write(tumIcerik);
            bw.close();
        } catch (IOException e) {
            System.out.println("Dosya guncelleme hatasi: " + e.getMessage());
        }
    }

    // UcusBagliListe sinifinin tum ucuslari kaydetmesi icin
    public static void ucuslariDosyayaKaydet(String tumVeriler) {
        dosyayiYenidenYaz(UCUS_DOSYASI, tumVeriler);
    }

    // Yolcuyu yolcular.abg formatina cevirir: tc;adSoyad;biletNo;koltukNo;ucusKodu
    private static String yolcuSatiri(YolcuNode yolcu) {
        return yolcu.tcNo + ";" +
               yolcu.adSoyad + ";" +
               yolcu.biletNo + ";" +
               yolcu.koltukNo + ";" +
               yolcu.ucusKodu;
    }

    // Yeni kaydedilen yolcuyu yolcular.abg dosyasinin sonuna ekler
    public static void yolcuyuDosyayaEkle(YolcuNode yolcu) {
        dosyayaSatirYaz(YOLCU_DOSYASI, yolcuSatiri(yolcu));
    }
}