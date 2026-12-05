package airbridge.gui;

import airbridge.datastructures.UcusAgaci;
import airbridge.datastructures.UcusBagliListe;
import airbridge.datastructures.UcusHashTable;
import airbridge.model.AgacNode;
import airbridge.model.UcusNode;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class SorgulamaPanel extends JPanel {
    private final UcusBagliListe ucusListesi;
    private final DefaultTableModel tabloModel;
    private final JTable tablo;
    private final JTextField kodAlani;
    private final JTextField kalkisAlani;
    private final JTextField varisAlani;
    private final JLabel durumLabel;

    public SorgulamaPanel(UcusBagliListe ucusListesi) {
        this.ucusListesi = ucusListesi;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Ust kontrol paneli
        JPanel ustPanel = new JPanel(new GridLayout(2, 1, 8, 8));

        // Satir 1: Hash Table ile Ucus Kodu Arama + BST Sirala + Tumunu Goster
        JPanel satir1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        satir1.add(new JLabel("Ucus Kodu (Hash Table):"));
        kodAlani = new JTextField(12);
        JButton kodAraBtn = new JButton("Kod ile Ara");
        JButton bstSiralaBtn = new JButton("Saate Gore Sirala (BST)");
        JButton tumunuGosterBtn = new JButton("Tum Ucuslar");

        satir1.add(kodAlani);
        satir1.add(kodAraBtn);
        satir1.add(bstSiralaBtn);
        satir1.add(tumunuGosterBtn);

        // Satir 2: Kalkis - Varis Rotasina Gore Arama
        JPanel satir2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        satir2.add(new JLabel("Kalkis:"));
        kalkisAlani = new JTextField(12);
        satir2.add(kalkisAlani);
        satir2.add(new JLabel("Varis:"));
        varisAlani = new JTextField(12);
        satir2.add(varisAlani);
        JButton rotaAraBtn = new JButton("Rotaya Gore Ara");
        satir2.add(rotaAraBtn);

        ustPanel.add(satir1);
        ustPanel.add(satir2);

        // Orta tablo alani (hucreler duzenlenemez)
        String[] sutunlar = {"Ucus Kodu", "Ucak ID", "Havayolu", "Kalkis", "Varis", "Tarih", "Kalkis Saati", "Varis Saati", "Durum"};
        tabloModel = new DefaultTableModel(sutunlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablo = new JTable(tabloModel);
        tablo.setRowHeight(24);
        JScrollPane scrollPane = new JScrollPane(tablo);

        // Alt bilgi cubugu
        durumLabel = new JLabel("Hazir.");
        durumLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));

        // Buton aksiyonlari
        kodAraBtn.addActionListener(e -> hashIleAra());
        rotaAraBtn.addActionListener(e -> rotayaGoreAra());
        bstSiralaBtn.addActionListener(e -> bstIleSirala());
        tumunuGosterBtn.addActionListener(e -> tumUcuslariListele());

        add(ustPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(durumLabel, BorderLayout.SOUTH);

        tumUcuslariListele();
    }

    private void tabloyaSatirEkle(UcusNode u) {
        tabloModel.addRow(new Object[]{
            u.ucusKodu, u.ucakId, u.havayolu, u.kalkisYeri, u.varisYeri,
            u.tarih, u.kalkisSaati, u.varisSaati, u.durum.getLabel()
        });
    }

    private void hashIleAra() {
        String aranan = kodAlani.getText().trim();
        if (aranan.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lutfen bir ucus kodu girin!", "Uyari", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Guncel bagli listeden Hash Table olusturup O(1) arama yap
        UcusHashTable hashTablosu = new UcusHashTable();
        UcusNode gecici = ucusListesi.getHead();
        while (gecici != null) {
            hashTablosu.ekle(gecici);
            gecici = gecici.next;
        }

        tabloModel.setRowCount(0);
        UcusNode bulunan = hashTablosu.ara(aranan);
        if (bulunan != null) {
            tabloyaSatirEkle(bulunan);
            durumLabel.setText("Hash Table sonucu: " + aranan + " bulundu.");
        } else {
            durumLabel.setText("Hash Table sonucu: " + aranan + " bulunamadi.");
            JOptionPane.showMessageDialog(this, "Bu koda ait ucus bulunamadi: " + aranan, "Bilgi", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void rotayaGoreAra() {
        String kalkis = kalkisAlani.getText().trim().toLowerCase();
        String varis = varisAlani.getText().trim().toLowerCase();

        if (kalkis.isEmpty() || varis.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kalkis ve varis yerini girin!", "Uyari", JOptionPane.WARNING_MESSAGE);
            return;
        }

        tabloModel.setRowCount(0);
        int sayac = 0;
        UcusNode gecici = ucusListesi.getHead();
        while (gecici != null) {
            if (gecici.kalkisYeri.toLowerCase().contains(kalkis)
                    && gecici.varisYeri.toLowerCase().contains(varis)) {
                tabloyaSatirEkle(gecici);
                sayac++;
            }
            gecici = gecici.next;
        }

        durumLabel.setText("Rota arama sonucu: " + sayac + " ucus bulundu.");
    }

    private void bstIleSirala() {
        UcusAgaci agac = new UcusAgaci();
        UcusNode gecici = ucusListesi.getHead();
        while (gecici != null) {
            agac.ekle(gecici);
            gecici = gecici.next;
        }

        tabloModel.setRowCount(0);
        inorderTabloyaEkle(agac.getKok());
        durumLabel.setText("Ucuslar kalkis saatine gore (BST In-Order) siralandi. Toplam: " + tabloModel.getRowCount());
    }

    private void inorderTabloyaEkle(AgacNode dugum) {
        if (dugum == null) {
            return;
        }
        inorderTabloyaEkle(dugum.sol);
        tabloyaSatirEkle(dugum.ucus);
        inorderTabloyaEkle(dugum.sag);
    }

    private void tumUcuslariListele() {
        tabloModel.setRowCount(0);
        UcusNode gecici = ucusListesi.getHead();
        while (gecici != null) {
            tabloyaSatirEkle(gecici);
            gecici = gecici.next;
        }
        durumLabel.setText("Toplam " + tabloModel.getRowCount() + " ucus listelendi.");
    }
}