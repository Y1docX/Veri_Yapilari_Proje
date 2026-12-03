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

        add(ustPanel, BorderLayout.NORTH);

        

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

        JScrollPane kaydirma = new JScrollPane(tablo);

        add(kaydirma, BorderLayout.CENTER);

        tabloYenile();
    }

    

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
}