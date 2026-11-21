package airbridge;

import airbridge.model.FlightStatus;
import airbridge.datastructures.UcusBagliListe;
import airbridge.model.FlightStatus;

public class UcusTest {
    public static void main(String[] args) {

        UcusBagliListe liste = new UcusBagliListe();


        liste.dosyadanUcuslariYukle();

        boolean sonuc = liste.durumGuncelle("TK2026", FlightStatus.GECIKMELI);

        System.out.println("Guncelleme basarili mi: " + sonuc);
        liste.ucuslariListele();
    }
}
