package airbridge.gui;

import airbridge.AirBridgeGUI;
import java.awt.*;
import java.io.*;
import java.util.regex.Pattern;
import javax.swing.*;

public class LoginGUI extends JFrame {
    private static final String KULLANICI_DOSYASI = "kullanicilar.abg";
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private JTextField emailAlani;
    private JPasswordField sifreAlani;

    public LoginGUI() {
        varsayilanKullaniciKontrol();

        setTitle("AirBridge - Personel Girisi");
        setSize(420, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        // Ust lacivert baslik
        JPanel ustPanel = new JPanel();
        ustPanel.setBackground(new Color(24, 49, 83));
        ustPanel.setBorder(BorderFactory.createEmptyBorder(18, 15, 18, 15));
        JLabel baslik = new JLabel("AIRBRIDGE GIRIS SISTEMI");
        baslik.setForeground(Color.WHITE);
        baslik.setFont(new Font("Segoe UI", Font.BOLD, 17));
        ustPanel.add(baslik);

        // Orta form alani
        JPanel formPanel = new JPanel(new GridLayout(4, 1, 8, 8));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 35, 10, 35));

        JLabel emailLabel = new JLabel("E-posta Adresi:");
        emailLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        emailAlani = new JTextField();

        JLabel sifreLabel = new JLabel("Sifre:");
        sifreLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sifreAlani = new JPasswordField();

        formPanel.add(emailLabel);
        formPanel.add(emailAlani);
        formPanel.add(sifreLabel);
        formPanel.add(sifreAlani);

        // Alt buton alani
        JPanel butonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        JButton girisBtn = new JButton("Giris Yap");
        JButton kayitBtn = new JButton("Kayit Ol");

        girisBtn.setPreferredSize(new Dimension(120, 34));
        kayitBtn.setPreferredSize(new Dimension(120, 34));

        girisBtn.addActionListener(e -> girisYap());
        kayitBtn.addActionListener(e -> kayitOl());

        // Enter tusuna basinca giris yapsin
        getRootPane().setDefaultButton(girisBtn);

        butonPanel.add(girisBtn);
        butonPanel.add(kayitBtn);

        add(ustPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(butonPanel, BorderLayout.SOUTH);
    }

    private void varsayilanKullaniciKontrol() {
        File dosya = new File(KULLANICI_DOSYASI);
        if (!dosya.exists()) {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(dosya, true))) {
                bw.write("admin@airbridge.com;1234");
                bw.newLine();
            } catch (IOException ignored) {
            }
        }
    }

    private boolean emailGecerliMi(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    private boolean emailKayitliMi(String email) {
        try (BufferedReader br = new BufferedReader(new FileReader(KULLANICI_DOSYASI))) {
            String satir;
            while ((satir = br.readLine()) != null) {
                String[] parcalar = satir.split(";");
                if (parcalar.length >= 2 && parcalar[0].equalsIgnoreCase(email)) {
                    return true;
                }
            }
        } catch (IOException ignored) {
        }
        return false;
    }

    private void girisYap() {
        String email = emailAlani.getText().trim();
        String sifre = new String(sifreAlani.getPassword()).trim();

        if (!emailGecerliMi(email)) {
            JOptionPane.showMessageDialog(this, "Lutfen gecerli bir e-posta adresi girin!", "Hatali E-posta", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (sifre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Sifre alani bos birakilamaz!", "Uyari", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean dogrulandi = false;
        try (BufferedReader br = new BufferedReader(new FileReader(KULLANICI_DOSYASI))) {
            String satir;
            while ((satir = br.readLine()) != null) {
                String[] parcalar = satir.split(";");
                if (parcalar.length >= 2 && parcalar[0].equalsIgnoreCase(email) && parcalar[1].equals(sifre)) {
                    dogrulandi = true;
                    break;
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Kullanici dosyasi okunamadi!", "Hata", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (dogrulandi) {
            dispose(); // Giris penceresini kapat
            SwingUtilities.invokeLater(() -> {
                AirBridgeGUI anaPencere = new AirBridgeGUI();
                anaPencere.setVisible(true);
            });
        } else {
            JOptionPane.showMessageDialog(this, "E-posta veya sifre hatali!", "Giris Basarisiz", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void kayitOl() {
        String email = emailAlani.getText().trim();
        String sifre = new String(sifreAlani.getPassword()).trim();

        if (!emailGecerliMi(email)) {
            JOptionPane.showMessageDialog(this, "Kayit icin gecerli bir e-posta adresi girin!", "Hatali E-posta", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (sifre.length() < 4) {
            JOptionPane.showMessageDialog(this, "Sifre en az 4 karakter olmalidir!", "Zayif Sifre", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (emailKayitliMi(email)) {
            JOptionPane.showMessageDialog(this, "Bu e-posta adresi zaten kayitli!", "Uyari", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(KULLANICI_DOSYASI, true))) {
            bw.write(email + ";" + sifre);
            bw.newLine();
            JOptionPane.showMessageDialog(this, "Kayit basarili! Simdi giris yapabilirsiniz.", "Basarili", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Kayit sirasinda hata olustu!", "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            LoginGUI login = new LoginGUI();
            login.setVisible(true);
        });
    }
}