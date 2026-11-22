package airbridge;

import airbridge.datastructures.UcusBagliListe;
import airbridge.model.UcusNode;

public class UcusTest {
    public static void main(String[] args) {
        UcusBagliListe liste = new UcusBagliListe();

        liste.dosyadanUcuslariYukle();

        boolean sonuc = liste.ucusSil("TK2026");

        System.out.println("Silme basarili mi: " + sonuc);

        liste.ucuslariListele();

    
}

}