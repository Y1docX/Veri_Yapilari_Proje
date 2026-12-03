package airbridge.gui;

import airbridge.datastructures.UcusBagliListe;
import airbridge.model.UcusNode;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class UcusPanel extends JPanel {

    private UcusBagliListe ucusListesi;

    private JTextField ucusKodu;
    private JTextField ucakId;
    private JTextField havayolu;
    private JTextField kalkisYeri;
    private JTextField varisYeri;
    private JTextField tarih;
    private JTextField kalkisSaati;
    private JTextField varisSaati;

    private JTable tablo;
    private DefaultTableModel tabloModeli;

    public UcusPanel(UcusBagliListe ucusListesi) {

        this.ucusListesi = ucusListesi;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel baslik = new JLabel(
            "Ucus Operasyon Yonetimi", SwingConstants.CENTER);

        baslik.setFont(new Font("Segoe UI", Font.BOLD, 18));

        // Ucus ekleme formu

        JPanel form = new JPanel(new GridLayout(4, 4, 10, 10));

        ucusKodu = new JTextField();
        ucakId = new JTextField();
        havayolu = new JTextField();
        kalkisYeri = new JTextField();
        varisYeri = new JTextField();
        tarih = new JTextField();
        kalkisSaati = new JTextField();
        varisSaati = new JTextField();

        form.add(new JLabel("Ucus Kodu:"));
        form.add(ucusKodu);

        form.add(new JLabel("Ucak ID:"));
        form.add(ucakId);

        form.add(new JLabel("Havayolu:"));
        form.add(havayolu);

        form.add(new JLabel("Kalkis Yeri:"));
        form.add(kalkisYeri);

        form.add(new JLabel("Varis Yeri:"));
        form.add(varisYeri);

        form.add(new JLabel("Tarih:"));
        form.add(tarih);

        form.add(new JLabel("Kalkis Saati:"));
        form.add(kalkisSaati);

        form.add(new JLabel("Varis Saati:"));
        form.add(varisSaati);

        JPanel ustPanel = new JPanel(new BorderLayout(10, 10));

        ustPanel.add(baslik, BorderLayout.NORTH);
        ustPanel.add(form, BorderLayout.CENTER);

        // Ucus ekleme butonu

        JButton ekleButonu = new JButton("Ucus Ekle");

        ekleButonu.addActionListener(e -> ucusEkle());

        ustPanel.add(ekleButonu, BorderLayout.SOUTH);

        add(ustPanel, BorderLayout.NORTH);

        // Ucus tablosu

        String[] sutunlar = {
            "Ucus Kodu",
            "Ucak ID",
            "Havayolu",
            "Kalkis Yeri",
            "Varis Yeri",
            "Tarih",
            "Kalkis Saati",
            "Varis Saati",
            "Durum"
        };

        tabloModeli = new DefaultTableModel(sutunlar, 0) {

            @Override
            public boolean isCellEditable(int satir, int sutun) {
                return false;
            }
        };

        tablo = new JTable(tabloModeli);

        tablo.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION);

        JScrollPane kaydirma = new JScrollPane(tablo);

        add(kaydirma, BorderLayout.CENTER);

        // Ucus silme butonu

        JPanel altPanel = new JPanel(new FlowLayout());

        JButton silButonu = new JButton("Ucus Sil");

        silButonu.addActionListener(e -> ucusSil());

        altPanel.add(silButonu);

        add(altPanel, BorderLayout.SOUTH);

        tabloYenile();
    }

    // Bagli listedeki ucuslari tabloya aktarma

    public void tabloYenile() {

        tabloModeli.setRowCount(0);

        UcusNode gecici = ucusListesi.getHead();

        while (gecici != null) {

            Object[] satir = {
                gecici.ucusKodu,
                gecici.ucakId,
                gecici.havayolu,
                gecici.kalkisYeri,
                gecici.varisYeri,
                gecici.tarih,
                gecici.kalkisSaati,
                gecici.varisSaati,
                gecici.durum.getLabel()
            };

            tabloModeli.addRow(satir);

            gecici = gecici.next;
        }
    }

    // Yeni ucus ekleme

    private void ucusEkle() {

        String kod = ucusKodu.getText().trim();
        String ucak = ucakId.getText().trim();
        String firma = havayolu.getText().trim();
        String kalkis = kalkisYeri.getText().trim();
        String varis = varisYeri.getText().trim();
        String ucusTarihi = tarih.getText().trim();
        String kalkisSaat = kalkisSaati.getText().trim();
        String varisSaat = varisSaati.getText().trim();

        if (kod.isEmpty() || ucak.isEmpty() ||
            firma.isEmpty() || kalkis.isEmpty() ||
            varis.isEmpty() || ucusTarihi.isEmpty() ||
            kalkisSaat.isEmpty() || varisSaat.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                "Tum alanlari doldurunuz.");

            return;
        }

        if (ucusListesi.ucusBul(kod) != null) {

            JOptionPane.showMessageDialog(this,
                "Bu ucus kodu zaten mevcut.");

            return;
        }

        UcusNode yeniUcus = new UcusNode(
            kod,
            ucak,
            firma,
            kalkis,
            varis,
            ucusTarihi,
            kalkisSaat,
            varisSaat
        );

        ucusListesi.ucusEkle(yeniUcus);

        tabloYenile();

        ucusKodu.setText("");
        ucakId.setText("");
        havayolu.setText("");
        kalkisYeri.setText("");
        varisYeri.setText("");
        tarih.setText("");
        kalkisSaati.setText("");
        varisSaati.setText("");

        JOptionPane.showMessageDialog(this,
            "Ucus basariyla eklendi.");
    }

    // Ucus silme

    private void ucusSil() {

        int seciliSatir = tablo.getSelectedRow();

        if (seciliSatir == -1) {

            JOptionPane.showMessageDialog(this,
                "Lutfen silinecek ucusu seciniz.");

            return;
        }

        String kod = tablo.getValueAt(
            seciliSatir, 0).toString();

        int onay = JOptionPane.showConfirmDialog(
            this,
            kod + " kodlu ucusu silmek istiyor musunuz?",
            "Ucus Silme",
            JOptionPane.YES_NO_OPTION
        );

        if (onay == JOptionPane.YES_OPTION) {

            boolean sonuc = ucusListesi.ucusSil(kod);

            if (sonuc) {

                tabloYenile();

                JOptionPane.showMessageDialog(this,
                    "Ucus basariyla silindi.");

            } else {

                JOptionPane.showMessageDialog(this,
                    "Ucus bulunamadi.");
            }
        }
    }
}