package airbridge.gui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import javax.imageio.ImageIO;
import javax.swing.*;

public class BiletQR {

    public static void goster(Component parent, String tcNo, String adSoyad, String biletNo, String koltukNo, String ucusKodu) {
        String biletVerisi = "AIRBRIDGE BILET\n"
                + "Ucus: " + ucusKodu + "\n"
                + "Yolcu: " + adSoyad + "\n"
                + "TC: " + tcNo + "\n"
                + "Bilet No: " + biletNo + "\n"
                + "Koltuk: " + koltukNo;

        Frame owner = (parent != null) ? (Frame) SwingUtilities.getWindowAncestor(parent) : null;
        JDialog dialog = new JDialog(owner, "AirBridge - Bilet QR Kodu", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setSize(360, 470);
        dialog.setLocationRelativeTo(parent);
        dialog.setLayout(new BorderLayout(10, 10));

        // Ust baslik
        JPanel ustPanel = new JPanel();
        ustPanel.setBackground(new Color(24, 49, 83));
        ustPanel.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        JLabel baslik = new JLabel("UCUS KARTI / BOARDING PASS");
        baslik.setForeground(Color.WHITE);
        baslik.setFont(new Font("Segoe UI", Font.BOLD, 15));
        ustPanel.add(baslik);

        // QR Gorsel Alani
        JLabel qrLabel = new JLabel("QR kod olusturuluyor...", SwingConstants.CENTER);
        qrLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        try {
            String encoded = URLEncoder.encode(biletVerisi, StandardCharsets.UTF_8);
            String qrUrl = "https://api.qrserver.com/v1/create-qr-code/?size=220x220&data=" + encoded;
            BufferedImage qrImage = ImageIO.read(URI.create(qrUrl).toURL());
            if (qrImage != null) {
                qrLabel.setText("");
                qrLabel.setIcon(new ImageIcon(qrImage));
            } else {
                qrLabel.setText("QR kod yuklenemedi.");
            }
        } catch (Exception e) {
            qrLabel.setText("<html><center>Internet baglantisi yok.<br>QR olusturulamadi.</center></html>");
        }

        // Alt bilet ozeti
        JPanel bilgiPanel = new JPanel(new GridLayout(5, 1, 4, 4));
        bilgiPanel.setBorder(BorderFactory.createEmptyBorder(0, 25, 15, 25));
        bilgiPanel.add(new JLabel("Ucus Kodu : " + ucusKodu));
        bilgiPanel.add(new JLabel("Yolcu     : " + adSoyad));
        bilgiPanel.add(new JLabel("TC No     : " + tcNo));
        bilgiPanel.add(new JLabel("Bilet No  : " + biletNo));
        bilgiPanel.add(new JLabel("Koltuk No : " + koltukNo));

        dialog.add(ustPanel, BorderLayout.NORTH);
        dialog.add(qrLabel, BorderLayout.CENTER);
        dialog.add(bilgiPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    // Hizli test icin
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            goster(null, "12345678901", "Yigitcan Kartal", "BLT001", "1A", "TK101");
            System.exit(0);
        });
    }
}