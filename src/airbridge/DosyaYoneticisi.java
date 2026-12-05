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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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

    // yolcular.abg her zaman UTF-8 okunup yazilir (ExcelAktarici da UTF-8 okuyor),
    // boylece Turkce isimler isletim sisteminden bagimsiz olarak bozulmaz
    private static Path yolcuDosyasi = Path.of(YOLCU_DOSYASI);

    // Testlerin gercek yolcular.abg yerine gecici bir dosya kullanabilmesi icin
    static void yolcuDosyasiniDegistir(Path yeniYol) {
        yolcuDosyasi = yeniYol;
    }

    // Yolcuyu yolcular.abg formatina cevirir: tc;adSoyad;biletNo;koltukNo;ucusKodu
    private static String yolcuSatiri(YolcuNode yolcu) {
        return String.join(";", yolcu.tcNo, yolcu.adSoyad, yolcu.biletNo, yolcu.koltukNo, yolcu.ucusKodu);
    }

    // Dosyadaki satirlari UTF-8 olarak okur, dosya yoksa bos akis doner.
    // Tum dosya once okunur; boylece dosya acik kalmaz ve okuma bitmeden yazma yapilmaz.
    private static Stream<String> yolcuSatirlariniOku() throws IOException {
        if (Files.notExists(yolcuDosyasi)) {
            return Stream.empty();
        }
        return new String(Files.readAllBytes(yolcuDosyasi), StandardCharsets.UTF_8).lines();
    }

    // Yeni kaydedilen yolcuyu yolcular.abg dosyasinin sonuna ekler
    public static void yolcuyuDosyayaEkle(YolcuNode yolcu) {
        try {
            Files.writeString(yolcuDosyasi, yolcuSatiri(yolcu) + "\n", StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.out.println("Yolcu dosyasina yazarken hata olustu: " + e.getMessage());
        }
    }

    // yolcular.abg'deki her yolcuyu ucus koduna gore ilgili ucusun yolcu listesine yukler
    public static void dosyadanYolculariYukle(UcusBagliListe ucusListesi) {
        try {
            yolcuSatirlariniOku()
                    .map(satir -> satir.split(";", -1))
                    .filter(veriler -> veriler.length == 5) // bos veya bozuk satirlari atla
                    .forEach(veriler -> {
                        UcusNode ucus = ucusListesi.ucusBul(veriler[4]);

                        // ucusu silinmis yolcular yuklenmez
                        if (ucus != null) {
                            ucus.yolcular.dosyadanYolcuEkle(veriler[0], veriler[1], veriler[2], veriler[3], veriler[4]);
                        }
                    });
        } catch (IOException e) {
            System.out.println("Yolcu dosyasi okuma hatasi: " + e.getMessage());
        }
    }

    // Silinen yolcunun satirini yolcular.abg dosyasindan kaldirir.
    // Ayni ucusta koltuk no tekrar edemedigi icin ucus kodu + koltuk no ile eslestirilir.
    public static void yolcuyuDosyadanSil(YolcuNode yolcu) {
        yolcuSatirlariniTemizle(yolcu.ucusKodu, yolcu.koltukNo);
    }

    // Ucus silindiginde o ucusa ait tum yolcu satirlarini kaldirir
    public static void ucusunYolculariniDosyadanSil(String ucusKodu) {
        yolcuSatirlariniTemizle(ucusKodu, null);
    }

    // koltukNo null ise o ucusa ait tum yolcu satirlari silinir
    private static void yolcuSatirlariniTemizle(String ucusKodu, String koltukNo) {
        try {
            String kalanSatirlar = yolcuSatirlariniOku()
                    .filter(satir -> !satir.isBlank())
                    .filter(satir -> !silinecekSatirMi(satir, ucusKodu, koltukNo))
                    .map(satir -> satir + "\n")
                    .collect(Collectors.joining());

            Files.writeString(yolcuDosyasi, kalanSatirlar, StandardCharsets.UTF_8);
        } catch (IOException e) {
            // okuma basarisizsa yazmaya hic gelinmez, dosya bosaltilmamis olur
            System.out.println("Yolcu dosyasi guncelleme hatasi: " + e.getMessage());
        }
    }

    private static boolean silinecekSatirMi(String satir, String ucusKodu, String koltukNo) {
        String[] veriler = satir.split(";", -1);
        return veriler.length == 5
                && veriler[4].equals(ucusKodu)
                && (koltukNo == null || veriler[3].equalsIgnoreCase(koltukNo));
    }
}