package airbridge;

import airbridge.datastructures.UcusBagliListe;
import airbridge.model.UcusNode;

public class UcusTest {
    public static void main(String[] args) {

    UcusBagliListe liste = new UcusBagliListe();

    liste.dosyadanUcuslariYukle();

    boolean sonuc = liste.saatErtele("TK2026", "12:00", "13:15");

    System.out.println("Erteleme basarili mi: " + sonuc);

    UcusNode ucus = liste.ucusBul("TK2026");

    if (ucus != null) {
        System.out.println("Ucus Kodu: " + ucus.ucusKodu);
        System.out.println("Yeni Kalkis: " + ucus.kalkisSaati);
        System.out.println("Yeni Varis: " + ucus.varisSaati);
        System.out.println("Durum: " + ucus.durum.getLabel());
    }
}

}