package airbridge;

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

    // Program ilk acildiginda .abg dosyasi yoksa olusturur, varsa verileri okur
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

    // Program acilisinda ucuslar.abg icindeki satirlari okuma (Bagli listeye aktarilacak)
    public static void ucuslariDosyadanYukle() {
        dosyalariKontrolEt();
        try (BufferedReader br = new BufferedReader(new FileReader(UCUS_DOSYASI))) {
            String satir;
            while ((satir = br.readLine()) != null) {
                if (!satir.trim().isEmpty()) {
                    // ";" ile ayrilmis verileri parcalayip FlightLinkedList'e ekleyecegiz
                    String[] veriler = satir.split(";");
                }
            }
        } catch (IOException e) {
            System.out.println("Ucus dosyasi okuma hatasi: " + e.getMessage());
        }
    }

    // Kaydet butonuna basildiginda Bagli Listedeki tum verileri sifirdan dosyaya yazar
    public static void ucuslariDosyayaKaydet(String tumUcusVerisi) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(UCUS_DOSYASI, false))) {
            bw.write(tumUcusVerisi);
            bw.flush();
        } catch (IOException e) {
            System.out.println("Ucus dosyasi yazma hatasi: " + e.getMessage());
        }
    }
// Dosyaya yeni bir kayit eklemek icin (true parametresi silmeden altina eklemesini saglar)
    public static void dosyayaSatirYaz(String dosyaAdi, String satir) {
        try {
            FileWriter fw = new FileWriter(dosyaAdi, true);
            BufferedWriter bw = new BufferedWriter(fw);
            
            bw.write(satir);
            bw.newLine(); // Alt satira gec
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
}