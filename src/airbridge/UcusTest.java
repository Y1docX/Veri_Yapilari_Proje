package airbridge;

import airbridge.model.UcusNode;
import airbridge.datastructures.UcusBagliListe;

public class UcusTest {
    public static void main(String[] args) {

        UcusBagliListe liste = new UcusBagliListe();

        UcusNode ucus1 = new UcusNode(
            "TK2026", "TCABC", "THY",
            "Istanbul", "Ankara",
            "05.11.2026", "10:00", "11:15"
        );

        liste.ucusEkle(ucus1);

        liste.ucuslariListele();

        liste.ucuslariKaydet();

        System.out.println("Ucuslar dosyaya kaydedildi.");
    }
}
