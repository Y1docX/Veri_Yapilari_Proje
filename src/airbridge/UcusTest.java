package airbridge;

import airbridge.datastructures.UcusBagliListe;
import airbridge.model.UcusNode;

public class UcusTest {

    public static void main(String[] args) {

        UcusBagliListe liste = new UcusBagliListe();

        liste.dosyadanUcuslariYukle();

        UcusNode bulunanUcus = liste.ucusBul("TK2026");

        if (bulunanUcus != null) {
            System.out.println("Ucus bulundu: " + bulunanUcus.ucusKodu);
            System.out.println("Ucak ID: " + bulunanUcus.ucakId);
            System.out.println("Havayolu: " + bulunanUcus.havayolu);
            System.out.println("Kalkis Yeri: " + bulunanUcus.kalkisYeri);
            System.out.println("Varis Yeri: " + bulunanUcus.varisYeri);
            System.out.println("Tarih: " + bulunanUcus.tarih);
            System.out.println("Kalkis Saati: " + bulunanUcus.kalkisSaati);
            System.out.println("Varis Saati: " + bulunanUcus.varisSaati);
            System.out.println("Durum: " + bulunanUcus.durum.getLabel());
} else {
    System.out.println("Ucus bulunamadi.");
}
        
}
}
