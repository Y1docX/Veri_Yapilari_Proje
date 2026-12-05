package airbridge;

import airbridge.model.UcusNode;
import airbridge.datastructures.UcusAgaci;
import airbridge.datastructures.UcusBagliListe;

public class UcusAgaciTest {

    public static void main(String[] args) {

        UcusAgaci agac = new UcusAgaci();
        UcusBagliListe liste = new UcusBagliListe();

        UcusNode ucus1 = new UcusNode(
            "TK101", "TCABC", "THY",
            "Istanbul", "Ankara",
            "30.11.2026", "12:00", "13:00"
        );

        UcusNode ucus2 = new UcusNode(
            "TK202", "TCDEF", "THY",
            "Izmir", "Antalya",
            "30.11.2026", "09:00", "10:00"
        );

        UcusNode ucus3 = new UcusNode(
            "TK303", "TCGHI", "THY",
            "Istanbul", "Ankara",
            "30.11.2026", "15:00", "16:00"
        );

        agac.ekle(ucus1);
        agac.ekle(ucus2);
        agac.ekle(ucus3);

        System.out.println("SAATE GORE SIRALAMA:");
        agac.saateGoreSirala();

        liste.ucusEkle(ucus1);
        liste.ucusEkle(ucus2);
        liste.ucusEkle(ucus3);

        System.out.println("\nROTAYA GORE ARAMA:");
        liste.rotayaGoreAra("Istanbul", "Ankara");

        System.out.println("\nOLMAYAN ROTA TESTI:");
        liste.rotayaGoreAra("Bodrum", "Sivas");
    }
}
