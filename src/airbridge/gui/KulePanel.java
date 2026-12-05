package airbridge.gui;

import airbridge.datastructures.PistKuyrugu;
import airbridge.datastructures.PistVeDiziler;
import airbridge.model.KuyrukNode;
import airbridge.model.Pist;
import airbridge.model.PistDurumu;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class KulePanel extends JPanel {
    private static final Font YAZI_TIPI = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Color BASARI_RENGI = new Color(30, 120, 60);
    private static final Color HATA_RENGI = new Color(180, 30, 30);
    private static final int DURUM_SUTUNU = 2;

    private PistVeDiziler kule;
    private PistKuyrugu pistKuyrugu;

    private JLabel ozetEtiketi = new JLabel(" ");
    private JLabel durumMesaji = new JLabel(" ");
    private DefaultTableModel pistModeli = tabloModeli("No", "Pist", "Durum", "Ucus");
    private DefaultTableModel kuyrukModeli = tabloModeli("Sira", "Ucus Kodu", "Islem");
    private JTable pistTablosu = new JTable(pistModeli);
    private JTable kuyrukTablosu = new JTable(kuyrukModeli);
    private JTextField pistUcusKodu = new JTextField(8);
    private JTextField kuyrukUcusKodu = new JTextField(8);
    private JComboBox<String> islemTipi = new JComboBox<>(new String[] {"KALKIS", "INIS"});

    public KulePanel(PistVeDiziler kule, PistKuyrugu pistKuyrugu) {
        this.kule = kule;
        this.pistKuyrugu = pistKuyrugu;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));

        add(ustBolumuOlustur(), BorderLayout.NORTH);
        add(ortaBolumuOlustur(), BorderLayout.CENTER);
        durumMesaji.setName("durumMesaji");
        durumMesaji.setFont(new Font("Segoe UI", Font.BOLD, 13));
        add(durumMesaji, BorderLayout.SOUTH);

        yenile();
    }

    // iki tabloyu ve ozet satirini veri yapilarindan bastan doldurur
    public void yenile() {
        pistTablosunuDoldur();
        kuyrukTablosunuDoldur();
        int toplam = kule.pistSayisi();
        ozetEtiketi.setText("Toplam pist: " + toplam + "  |  Musait: " + kule.musaitPistSayisi()
                + "  |  Kuyrukta bekleyen: " + pistKuyrugu.ucakSayisi());
    }

    private DefaultTableModel tabloModeli(String... sutunlar) {
        // hucreler elle duzenlenemesin diye isCellEditable kapatildi
        return new DefaultTableModel(sutunlar, 0) {
            @Override
            public boolean isCellEditable(int satir, int sutun) {
                return false;
            }
        };
    }

    private JPanel ustBolumuOlustur() {
        JLabel baslik = new JLabel("Hava Trafik Kontrol Kulesi", SwingConstants.CENTER);
        baslik.setFont(new Font("Segoe UI", Font.BOLD, 18));
        ozetEtiketi.setName("ozet");
        ozetEtiketi.setFont(YAZI_TIPI);
        ozetEtiketi.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel ust = new JPanel(new GridLayout(2, 1, 0, 4));
        ust.add(baslik);
        ust.add(ozetEtiketi);
        return ust;
    }

    private JPanel ortaBolumuOlustur() {
        JPanel orta = new JPanel(new GridLayout(1, 2, 10, 0));
        orta.add(pistBolumuOlustur());
        orta.add(kuyrukBolumuOlustur());
        return orta;
    }

    private JPanel pistBolumuOlustur() {
        pistTablosu.setName("pistTablosu");
        tabloyuAyarla(pistTablosu);
        pistTablosu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        pistTablosu.getColumnModel().getColumn(DURUM_SUTUNU).setCellRenderer(new DurumRenkleyici());
        pistTablosu.getColumnModel().getColumn(0).setPreferredWidth(40);

        pistUcusKodu.setName("pistUcusKodu");
        // dar pencerede tasmasin diye butonlar uc satira bolundu
        JPanel butonlar = new JPanel(new GridLayout(3, 1, 0, 4));
        butonlar.add(satirOlustur(
                butonOlustur("Pist Ekle", e -> pistEkle()),
                butonOlustur("Pist Sil", e -> pistSil())));
        butonlar.add(satirOlustur(
                butonOlustur("Musait Yap", e -> musaitYap()),
                butonOlustur("Bakima Al", e -> bakimaAl())));
        butonlar.add(satirOlustur(new JLabel("Ucus Kodu:"), pistUcusKodu,
                butonOlustur("Dolu Yap", e -> doluYap())));

        return bolumOlustur("Pistler", pistTablosu, butonlar);
    }

    private JPanel kuyrukBolumuOlustur() {
        kuyrukTablosu.setName("kuyrukTablosu");
        tabloyuAyarla(kuyrukTablosu);
        kuyrukTablosu.getColumnModel().getColumn(0).setPreferredWidth(50);

        kuyrukUcusKodu.setName("kuyrukUcusKodu");
        islemTipi.setName("islemTipi");
        // iki tablonun alti ayni hizada bitsin diye pist bolumu gibi uc satir, sonuncusu bos
        JPanel butonlar = new JPanel(new GridLayout(3, 1, 0, 4));
        butonlar.add(satirOlustur(new JLabel("Ucus Kodu:"), kuyrukUcusKodu, islemTipi,
                butonOlustur("Kuyruga Ekle", e -> kuyrugaEkle())));
        butonlar.add(satirOlustur(butonOlustur("Siradakine Pist Ver", e -> siradakineIzinVer())));

        return bolumOlustur("Bekleme Kuyrugu (Queue)", kuyrukTablosu, butonlar);
    }

    private JPanel bolumOlustur(String baslik, JTable tablo, JPanel butonlar) {
        JPanel bolum = new JPanel(new BorderLayout(0, 6));
        bolum.setBorder(BorderFactory.createTitledBorder(baslik));
        bolum.add(new JScrollPane(tablo), BorderLayout.CENTER);
        bolum.add(butonlar, BorderLayout.SOUTH);
        return bolum;
    }

    private void tabloyuAyarla(JTable tablo) {
        tablo.setFont(YAZI_TIPI);
        tablo.setRowHeight(24);
        tablo.getTableHeader().setReorderingAllowed(false);
    }

    private JButton butonOlustur(String yazi, java.awt.event.ActionListener dinleyici) {
        JButton buton = new JButton(yazi);
        buton.setFont(YAZI_TIPI);
        buton.setMargin(new Insets(2, 6, 2, 6));
        buton.addActionListener(dinleyici);
        return buton;
    }

    private JPanel satirOlustur(Component... bilesenler) {
        JPanel satir = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        for (Component bilesen : bilesenler) {
            satir.add(bilesen);
        }
        return satir;
    }

    private void pistTablosunuDoldur() {
        pistModeli.setRowCount(0);
        for (int i = 0; i < kule.pistSayisi(); i++) {
            Pist pist = kule.pistGetir(i);
            String ucus = pist.aktifUcusKodu.equals("YOK") ? "-" : pist.aktifUcusKodu;
            pistModeli.addRow(new Object[] {pist.pistNo, pist.pistKodu, pist.durum.getLabel(), ucus});
        }
    }

    // kuyruga dokunmadan next ile gezilir
    private void kuyrukTablosunuDoldur() {
        kuyrukModeli.setRowCount(0);
        int sira = 1;
        for (KuyrukNode dugum = pistKuyrugu.siradakiUcus(); dugum != null; dugum = dugum.next) {
            kuyrukModeli.addRow(new Object[] {sira, dugum.ucusKodu, dugum.islemTipi});
            sira++;
        }
    }

    // secili satirin pist numarasi, secim yoksa -1 ve mesaj verir
    private int seciliPistNo() {
        int satir = pistTablosu.getSelectedRow();
        if (satir < 0) {
            mesajVer("Once tablodan bir pist secin.", false);
            return -1;
        }
        return (int) pistModeli.getValueAt(satir, 0);
    }

    private void mesajVer(String mesaj, boolean basariliMi) {
        durumMesaji.setForeground(basariliMi ? BASARI_RENGI : HATA_RENGI);
        durumMesaji.setText(mesaj);
    }

    private void pistEkle() {
        int yeniNo = kule.pistEkle();
        mesajVer("Pist-" + yeniNo + " eklendi.", true);
        yenile();
    }

    private void pistSil() {
        int pistNo = seciliPistNo();
        if (pistNo < 0) {
            return;
        }
        if (kule.pistSil(pistNo)) {
            mesajVer("Pist-" + pistNo + " silindi.", true);
        } else {
            mesajVer("Pist-" + pistNo + " silinemedi (dolu olabilir).", false);
        }
        yenile();
    }

    private void musaitYap() {
        int pistNo = seciliPistNo();
        if (pistNo < 0) {
            return;
        }
        if (kule.pistDurumuDegistir(pistNo, true, "YOK")) {
            mesajVer("Pist-" + pistNo + " musait yapildi.", true);
        } else {
            mesajVer("Pist-" + pistNo + " musait yapilamadi.", false);
        }
        yenile();
    }

    private void bakimaAl() {
        int pistNo = seciliPistNo();
        if (pistNo < 0) {
            return;
        }
        if (kule.pistiBakimaAl(pistNo)) {
            mesajVer("Pist-" + pistNo + " bakima alindi.", true);
        } else {
            mesajVer("Pist-" + pistNo + " bakima alinamadi.", false);
        }
        yenile();
    }

    private void doluYap() {
        int pistNo = seciliPistNo();
        if (pistNo < 0) {
            return;
        }
        String ucusKodu = pistUcusKodu.getText().trim();
        if (ucusKodu.isEmpty()) {
            mesajVer("Dolu yapmak icin bir ucus kodu yazin.", false);
            return;
        }
        if (kule.pistDurumuDegistir(pistNo, false, ucusKodu)) {
            mesajVer("Pist-" + pistNo + " dolu yapildi: " + ucusKodu, true);
            pistUcusKodu.setText("");
        } else {
            mesajVer("Pist-" + pistNo + " dolu yapilamadi (bakimda olabilir).", false);
        }
        yenile();
    }

    private void kuyrugaEkle() {
        String ucusKodu = kuyrukUcusKodu.getText().trim();
        if (ucusKodu.isEmpty()) {
            mesajVer("Kuyruga eklemek icin bir ucus kodu yazin.", false);
            return;
        }
        if (pistKuyrugu.kuyruktaMi(ucusKodu)) {
            mesajVer(ucusKodu + " zaten kuyrukta.", false);
            return;
        }
        pistKuyrugu.sirayaEkle(ucusKodu, (String) islemTipi.getSelectedItem());
        mesajVer(ucusKodu + " kuyruga eklendi.", true);
        kuyrukUcusKodu.setText("");
        yenile();
    }

    private void siradakineIzinVer() {
        KuyrukNode siradaki = pistKuyrugu.siradakiUcus();
        // ucak cagridan sonra kuyruktan cikacagi icin kodu once aliyoruz
        String ucusKodu = siradaki == null ? "" : siradaki.ucusKodu;
        int pistNo = kule.siradakineIzinVer(pistKuyrugu);
        if (pistNo == -1) {
            mesajVer("Kuyruk bos veya musait pist yok.", false);
            return;
        }
        mesajVer(ucusKodu + " ucusuna Pist-" + pistNo + " verildi.", true);
        yenile();
    }

    // Durum hucresini duruma gore boyar
    private class DurumRenkleyici extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tablo, Object deger,
                boolean secili, boolean odakli, int satir, int sutun) {
            super.getTableCellRendererComponent(tablo, deger, secili, odakli, satir, sutun);
            setHorizontalAlignment(SwingConstants.CENTER);
            setForeground(Color.BLACK);
            if (deger.equals(PistDurumu.MUSAIT.getLabel())) {
                setBackground(new Color(190, 235, 200));
            } else if (deger.equals(PistDurumu.DOLU.getLabel())) {
                setBackground(new Color(245, 190, 190));
            } else {
                setBackground(new Color(255, 215, 150));
            }
            return this;
        }
    }
}
