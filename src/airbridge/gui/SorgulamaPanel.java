package airbridge.gui;

import airbridge.datastructures.UcusBagliListe;
import java.awt.*;
import javax.swing.*;

public class SorgulamaPanel extends JPanel {
    private UcusBagliListe ucusListesi;

    public SorgulamaPanel(UcusBagliListe ucusListesi) {
        this.ucusListesi = ucusListesi;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel baslik = new JLabel("Ucus Sorgulama ve Siralama", SwingConstants.CENTER);
        baslik.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JLabel bilgi = new JLabel("Hash Table hizli arama, rota filtreleme ve BST saate gore siralama buraya eklenecek.", SwingConstants.CENTER);

        add(baslik, BorderLayout.NORTH);
        add(bilgi, BorderLayout.CENTER);
    }
}