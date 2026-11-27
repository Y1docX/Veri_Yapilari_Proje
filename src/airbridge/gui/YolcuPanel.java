package airbridge.gui;

import airbridge.datastructures.UcusBagliListe;
import java.awt.*;
import javax.swing.*;

public class YolcuPanel extends JPanel {
    private UcusBagliListe ucusListesi;

    public YolcuPanel(UcusBagliListe ucusListesi) {
        this.ucusListesi = ucusListesi;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel baslik = new JLabel("Yolcu Islemleri", SwingConstants.CENTER);
        baslik.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JLabel bilgi = new JLabel("Ucus secimi, yolcu kayit/silme/arama ve koltuk kontrolu buraya eklenecek.", SwingConstants.CENTER);

        add(baslik, BorderLayout.NORTH);
        add(bilgi, BorderLayout.CENTER);
    }
}