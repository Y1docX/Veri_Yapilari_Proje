package airbridge.gui;

import airbridge.datastructures.PistKuyrugu;
import airbridge.datastructures.PistVeDiziler;
import java.awt.*;
import javax.swing.*;

public class KulePanel extends JPanel {
    private PistVeDiziler kule;
    private PistKuyrugu pistKuyrugu;

    public KulePanel(PistVeDiziler kule, PistKuyrugu pistKuyrugu) {
        this.kule = kule;
        this.pistKuyrugu = pistKuyrugu;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel baslik = new JLabel("Hava Trafik Kontrol Kulesi", SwingConstants.CENTER);
        baslik.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JLabel bilgi = new JLabel("4 Pist durumu ve Pist Bekleme Kuyrugu (Queue) arayuzu buraya eklenecek.", SwingConstants.CENTER);

        add(baslik, BorderLayout.NORTH);
        add(bilgi, BorderLayout.CENTER);
    }
}