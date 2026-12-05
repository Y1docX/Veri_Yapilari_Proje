package airbridge;

import airbridge.datastructures.PistKuyrugu;
import airbridge.datastructures.PistVeDiziler;
import airbridge.datastructures.UcusBagliListe;
import airbridge.gui.KulePanel;
import airbridge.gui.SorgulamaPanel;
import airbridge.gui.UcusPanel;
import airbridge.gui.YolcuPanel;
import java.awt.*;
import javax.swing.*;

public class AirBridgeGUI extends JFrame {
    private PistVeDiziler kule;
    private PistKuyrugu pistKuyrugu;
    private UcusBagliListe ucusListesi;

    public AirBridgeGUI() {
        // Veri yapilarini baslat ve kayitli ucuslari yukle
        DosyaYoneticisi.dosyalariKontrolEt();
        ucusListesi = new UcusBagliListe();
        ucusListesi.dosyadanUcuslariYukle();
        kule = new PistVeDiziler(4);
        
        kule.dosyadanYukle(PistVeDiziler.TANIM_DOSYASI);
        pistKuyrugu = new PistKuyrugu();

        // Pencere temel ayarlari
        setTitle("AirBridge - Ucus Planlama ve Takip Sistemi");
        setSize(950, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Ekranda ortala
        setLayout(new BorderLayout());

        // Ust baslik cubugu
        JPanel ustPanel = new JPanel(new BorderLayout());
        ustPanel.setBackground(new Color(24, 49, 83));
        ustPanel.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel logo = new JLabel("AIRBRIDGE  |  Ucus Planlama ve Takip Sistemi");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        ustPanel.add(logo, BorderLayout.WEST);

        // Excel'e Aktar butonlari
        JPanel excelPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        excelPanel.setOpaque(false);

        JButton ucusExcelBtn = new JButton("Ucuslar (Excel)");
        JButton yolcuExcelBtn = new JButton("Yolcular (Excel)");

        ucusExcelBtn.addActionListener(e -> ExcelAktarici.ucuslariExceleAktar());
        yolcuExcelBtn.addActionListener(e -> ExcelAktarici.yolculariExceleAktar());

        excelPanel.add(ucusExcelBtn);
        excelPanel.add(yolcuExcelBtn);
        ustPanel.add(excelPanel, BorderLayout.EAST);

        // 4 Ana Sekme (JTabbedPane)
        JTabbedPane sekmeler = new JTabbedPane();
        sekmeler.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        sekmeler.addTab("Ucus Operasyon", new UcusPanel(ucusListesi));
        sekmeler.addTab("Kontrol Kulesi", new KulePanel(kule, pistKuyrugu));
        sekmeler.addTab("Yolcu Islemleri", new YolcuPanel(ucusListesi));
        sekmeler.addTab("Sorgulama ve Siralama", new SorgulamaPanel(ucusListesi));

        add(ustPanel, BorderLayout.NORTH);
        add(sekmeler, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        // Isletim sisteminin modern gorunumunu uygula
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            AirBridgeGUI pencere = new AirBridgeGUI();
            pencere.setVisible(true);
        });
    }
}