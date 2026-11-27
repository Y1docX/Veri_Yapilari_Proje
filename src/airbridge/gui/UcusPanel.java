package airbridge.gui;

import airbridge.datastructures.UcusBagliListe;
import java.awt.*;
import javax.swing.*;

public class UcusPanel extends JPanel {
    private UcusBagliListe ucusListesi;

    public UcusPanel(UcusBagliListe ucusListesi) {
        this.ucusListesi = ucusListesi;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel baslik = new JLabel("Ucus Operasyon Yonetimi", SwingConstants.CENTER);
        baslik.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JLabel bilgi = new JLabel("Ucus ekleme, silme, durum guncelleme ve tablo alani buraya eklenecek.", SwingConstants.CENTER);

        add(baslik, BorderLayout.NORTH);
        add(bilgi, BorderLayout.CENTER);
    }
}