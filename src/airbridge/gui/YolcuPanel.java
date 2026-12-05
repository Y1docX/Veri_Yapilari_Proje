package airbridge.gui;

import airbridge.datastructures.UcusBagliListe;
import airbridge.model.UcusNode;
import airbridge.model.YolcuNode;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class YolcuPanel extends JPanel {
    private UcusBagliListe ucusListesi;

    private JComboBox<String> ucusSecim;
    private JLabel yolcuSayisiLabel;

    private JTextField tcField;
    private JTextField adSoyadField;
    private JTextField biletField;
    private JTextField koltukField;
    private JTextField aramaField;

    private DefaultTableModel tabloModeli;
    private JTable yolcuTablosu;

    public YolcuPanel(UcusBagliListe ucusListesi) {
        this.ucusListesi = ucusListesi;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        add(ustPanelOlustur(), BorderLayout.NORTH);
        add(tabloPaneliOlustur(), BorderLayout.CENTER);
        add(kayitPaneliOlustur(), BorderLayout.EAST);

        ucuslariYenile();

        // Ucus Operasyon sekmesinde eklenen/silinen ucuslar sekmeye her gelindiginde gorunsun
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                ucuslariYenile();
            }
        });
    }

    // Baslik, ucus secimi, yolcu sayisi ve arama alani
    private JPanel ustPanelOlustur() {
        JPanel ustPanel = new JPanel(new BorderLayout(10, 8));

        JLabel baslik = new JLabel("Yolcu Islemleri");
        baslik.setFont(new Font("Segoe UI", Font.BOLD, 18));
        ustPanel.add(baslik, BorderLayout.NORTH);

        JPanel secimPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        ucusSecim = new JComboBox<>();
        ucusSecim.setPrototypeDisplayValue("TK0000  |  ISTANBUL > ANKARA  |  00:00");
        ucusSecim.addActionListener(e -> tabloyuYenile());
        yolcuSayisiLabel = new JLabel();

        secimPanel.add(new JLabel("Ucus:"));
        secimPanel.add(ucusSecim);
        secimPanel.add(Box.createHorizontalStrut(10));
        secimPanel.add(yolcuSayisiLabel);
        ustPanel.add(secimPanel, BorderLayout.WEST);

        JPanel aramaPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aramaField = new JTextField(12);
        JButton araBtn = new JButton("Ara");
        araBtn.addActionListener(e -> yolcuAra());
        aramaField.addActionListener(e -> yolcuAra()); // Enter ile de arasin

        aramaPanel.add(new JLabel("TC / Bilet No:"));
        aramaPanel.add(aramaField);
        aramaPanel.add(araBtn);
        ustPanel.add(aramaPanel, BorderLayout.EAST);

        return ustPanel;
    }

    // Secili ucusun yolcularini gosteren tablo ve altindaki islem butonlari
    private JPanel tabloPaneliOlustur() {
        JPanel tabloPanel = new JPanel(new BorderLayout(0, 8));

        String[] sutunlar = {"TC / Pasaport No", "Ad Soyad", "Bilet No", "Koltuk No", "Ucus Kodu"};
        tabloModeli = new DefaultTableModel(sutunlar, 0) {
            @Override
            public boolean isCellEditable(int satir, int sutun) {
                return false; // degisiklikler sadece form uzerinden yapilsin
            }
        };

        yolcuTablosu = new JTable(tabloModeli);
        yolcuTablosu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        yolcuTablosu.setRowHeight(24);
        yolcuTablosu.getTableHeader().setReorderingAllowed(false);
        tabloPanel.add(new JScrollPane(yolcuTablosu), BorderLayout.CENTER);

        JPanel butonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton silBtn = new JButton("Secili Yolcuyu Sil");
        JButton qrBtn = new JButton("Bilet QR Goster");
        silBtn.addActionListener(e -> seciliYolcuyuSil());
        qrBtn.addActionListener(e -> biletQrGoster());

        butonPanel.add(silBtn);
        butonPanel.add(qrBtn);
        tabloPanel.add(butonPanel, BorderLayout.SOUTH);

        return tabloPanel;
    }

    // Sagdaki yeni yolcu kayit formu
    private JPanel kayitPaneliOlustur() {
        JPanel kayitPanel = new JPanel(new GridBagLayout());
        kayitPanel.setBorder(BorderFactory.createTitledBorder("Yeni Yolcu Kaydi"));

        tcField = new JTextField(14);
        adSoyadField = new JTextField(14);
        biletField = new JTextField(14);
        koltukField = new JTextField(14);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        formSatiriEkle(kayitPanel, gbc, 0, "TC / Pasaport No:", tcField);
        formSatiriEkle(kayitPanel, gbc, 1, "Ad Soyad:", adSoyadField);
        formSatiriEkle(kayitPanel, gbc, 2, "Bilet No:", biletField);
        formSatiriEkle(kayitPanel, gbc, 3, "Koltuk No:", koltukField);

        JButton ekleBtn = new JButton("Yolcu Ekle");
        ekleBtn.addActionListener(e -> yolcuEkle());
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        kayitPanel.add(ekleBtn, gbc);

        // formu yukari yasla
        gbc.gridy = 5;
        gbc.weighty = 1;
        kayitPanel.add(Box.createVerticalGlue(), gbc);

        return kayitPanel;
    }

    private void formSatiriEkle(JPanel panel, GridBagConstraints gbc, int satir, String etiket, JTextField alan) {
        gbc.gridy = satir;
        gbc.gridx = 0;
        panel.add(new JLabel(etiket), gbc);
        gbc.gridx = 1;
        panel.add(alan, gbc);
    }

    // Ucus bagli listesini gezip secim kutusunu doldurur, onceki secimi korur
    public void ucuslariYenile() {
        String oncekiKod = seciliUcusKodu();

        ucusSecim.removeAllItems();
        UcusNode gecici = ucusListesi.getHead();
        while (gecici != null) {
            ucusSecim.addItem(gecici.ucusKodu + "  |  " + gecici.kalkisYeri + " > "
                    + gecici.varisYeri + "  |  " + gecici.kalkisSaati);
            gecici = gecici.next;
        }

        // onceki secili ucus hala varsa tekrar onu sec
        if (oncekiKod != null) {
            for (int i = 0; i < ucusSecim.getItemCount(); i++) {
                if (ucusSecim.getItemAt(i).startsWith(oncekiKod + "  |")) {
                    ucusSecim.setSelectedIndex(i);
                    break;
                }
            }
        }

        tabloyuYenile();
    }

    // Secim kutusundaki yazidan sadece ucus kodunu alir
    private String seciliUcusKodu() {
        Object secili = ucusSecim.getSelectedItem();
        if (secili == null) {
            return null;
        }
        return secili.toString().split("  \\|")[0];
    }

    private UcusNode seciliUcus() {
        String kod = seciliUcusKodu();
        if (kod == null) {
            return null;
        }
        return ucusListesi.ucusBul(kod);
    }

    // Secili ucusun yolcu bagli listesini gezip tabloyu bastan doldurur
    private void tabloyuYenile() {
        tabloModeli.setRowCount(0);
        UcusNode ucus = seciliUcus();

        if (ucus == null) {
            yolcuSayisiLabel.setText("Kayitli ucus yok");
            return;
        }

        YolcuNode gecici = ucus.yolcular.getHead();
        while (gecici != null) {
            tabloModeli.addRow(new Object[]{
                gecici.tcNo, gecici.adSoyad, gecici.biletNo, gecici.koltukNo, gecici.ucusKodu
            });
            gecici = gecici.next;
        }

        yolcuSayisiLabel.setText("Toplam yolcu: " + ucus.yolcular.yolcuSayisi());
    }

    private void yolcuEkle() {
        UcusNode ucus = seciliUcus();
        if (ucus == null) {
            uyariGoster("Once bir ucus secin.");
            return;
        }

        String tc = tcField.getText().trim();
        String adSoyad = adSoyadField.getText().trim();
        String bilet = biletField.getText().trim();
        String koltuk = koltukField.getText().trim().toUpperCase();

        if (tc.isEmpty() || adSoyad.isEmpty() || bilet.isEmpty() || koltuk.isEmpty()) {
            uyariGoster("Lutfen tum alanlari doldurun.");
            return;
        }

        // ';' dosyada alan ayiraci oldugu icin kayit bozulmasin
        if ((tc + adSoyad + bilet + koltuk).contains(";")) {
            uyariGoster("Alanlarda ';' karakteri kullanilamaz.");
            return;
        }

        if (ucus.yolcular.yolcuAra(tc) != null || ucus.yolcular.yolcuAra(bilet) != null) {
            uyariGoster("Bu TC/Pasaport veya bilet no ile bu ucusta zaten bir yolcu var.");
            return;
        }

        if (!ucus.yolcular.yolcuEkle(tc, adSoyad, bilet, koltuk, ucus.ucusKodu)) {
            uyariGoster(koltuk + " numarali koltuk bu ucusta zaten dolu!");
            return;
        }

        formuTemizle();
        tabloyuYenile();
        satiriSec(bilet);
    }

    private void seciliYolcuyuSil() {
        int satir = yolcuTablosu.getSelectedRow();
        if (satir == -1) {
            uyariGoster("Silmek icin tablodan bir yolcu secin.");
            return;
        }

        String adSoyad = tabloModeli.getValueAt(satir, 1).toString();
        String bilet = tabloModeli.getValueAt(satir, 2).toString();

        int cevap = JOptionPane.showConfirmDialog(this,
                adSoyad + " (" + bilet + ") yolcu kaydi silinsin mi?",
                "Yolcu Sil", JOptionPane.YES_NO_OPTION);
        if (cevap != JOptionPane.YES_OPTION) {
            return;
        }

        UcusNode ucus = seciliUcus();
        if (ucus != null && ucus.yolcular.yolcuSil(bilet)) {
            tabloyuYenile();
        } else {
            uyariGoster("Yolcu silinemedi.");
        }
    }

    // TC veya bilet no ile secili ucusta arar, bulursa tabloda o satiri secer
    private void yolcuAra() {
        UcusNode ucus = seciliUcus();
        if (ucus == null) {
            uyariGoster("Once bir ucus secin.");
            return;
        }

        String aranan = aramaField.getText().trim();
        if (aranan.isEmpty()) {
            uyariGoster("Aranacak TC veya bilet no girin.");
            return;
        }

        YolcuNode bulunan = ucus.yolcular.yolcuAra(aranan);
        if (bulunan == null) {
            yolcuTablosu.clearSelection();
            JOptionPane.showMessageDialog(this, "Bu ucusta '" + aranan + "' ile kayitli yolcu bulunamadi.",
                    "Yolcu Ara", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        satiriSec(bulunan.biletNo);
    }

    private void biletQrGoster() {
        int satir = yolcuTablosu.getSelectedRow();
        if (satir == -1) {
            uyariGoster("QR icin tablodan bir yolcu secin.");
            return;
        }

        String tc = tabloModeli.getValueAt(satir, 0).toString();
        String ad = tabloModeli.getValueAt(satir, 1).toString();
        String bilet = tabloModeli.getValueAt(satir, 2).toString();
        String koltuk = tabloModeli.getValueAt(satir, 3).toString();
        String ucusKodu = tabloModeli.getValueAt(satir, 4).toString();

        BiletQR.goster(this, tc, ad, bilet, koltuk, ucusKodu);
    }

    // Bilet no'su verilen yolcunun satirini secip gorunur yapar
    private void satiriSec(String biletNo) {
        for (int i = 0; i < tabloModeli.getRowCount(); i++) {
            if (tabloModeli.getValueAt(i, 2).equals(biletNo)) {
                yolcuTablosu.setRowSelectionInterval(i, i);
                yolcuTablosu.scrollRectToVisible(yolcuTablosu.getCellRect(i, 0, true));
                return;
            }
        }
    }

    private void formuTemizle() {
        tcField.setText("");
        adSoyadField.setText("");
        biletField.setText("");
        koltukField.setText("");
        tcField.requestFocus();
    }

    private void uyariGoster(String mesaj) {
        JOptionPane.showMessageDialog(this, mesaj, "Uyari", JOptionPane.WARNING_MESSAGE);
    }
}
