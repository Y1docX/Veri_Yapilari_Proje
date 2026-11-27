package airbridge;

import java.awt.Desktop;
import java.io.*;
import java.nio.charset.StandardCharsets;
import javax.swing.JOptionPane;

public class ExcelAktarici {

    public static void ucuslariExceleAktar() {
        String baslik = "Ucus Kodu;Ucak ID;Havayolu;Kalkis Yeri;Varis Yeri;Tarih;Kalkis Saati;Varis Saati;Durum";
        exceleAktar("ucuslar.abg", "ucuslar_rapor.csv", baslik);
    }

    public static void yolculariExceleAktar() {
        String baslik = "TC/Pasaport No;Ad Soyad;Bilet No;Koltuk No;Ucus Kodu";
        exceleAktar("yolcular.abg", "yolcular_rapor.csv", baslik);
    }

    private static void exceleAktar(String kaynakDosyaAdi, String hedefCsvAdi, String baslikSatiri) {
        File kaynak = new File(kaynakDosyaAdi);
        if (!kaynak.exists() || kaynak.length() == 0) {
            JOptionPane.showMessageDialog(null,
                    kaynakDosyaAdi + " dosyasi bos veya bulunamadi!",
                    "Uyari", JOptionPane.WARNING_MESSAGE);
            return;
        }

        File hedef = new File(hedefCsvAdi);

        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(kaynak), StandardCharsets.UTF_8));
             BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(hedef), StandardCharsets.UTF_8))) {

            // Excel'in Turkce karakterleri dogru okumasi icin UTF-8 BOM ekle
            bw.write('\uFEFF');
            bw.write(baslikSatiri);
            bw.newLine();

            String satir;
            while ((satir = br.readLine()) != null) {
                if (!satir.trim().isEmpty()) {
                    bw.write(satir);
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                    "Excel dosyasi olusturulurken hata olustu: " + e.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Olusan dosyayi dogrudan Excel'de ac
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(hedef);
            } else {
                JOptionPane.showMessageDialog(null,
                        "Dosya olusturuldu: " + hedef.getAbsolutePath(),
                        "Basarili", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                    "Dosya olusturuldu ancak otomatik acilamadi:\n" + hedef.getAbsolutePath(),
                    "Bilgi", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}