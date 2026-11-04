
package airbridge.datastructures;

import airbridge.model.UcusNode;

public class UcusBagliListe {

    private UcusNode head;

    public UcusBagliListe() {
        head = null;
    }

    public void ucusEkle(UcusNode yeniUcus) {

        if (head == null) {
            head = yeniUcus;
            return;
        }

        UcusNode gecici = head;

        while (gecici.next != null) {
            gecici = gecici.next;
        }

        gecici.next = yeniUcus;
    }

    public void ucuslariListele() {

        if (head == null) {
            System.out.println("Henuz ucus eklenmedi.");
            return;
        }

        UcusNode gecici = head;

        while (gecici != null) {
            System.out.println("Ucus Kodu: " + gecici.ucusKodu);
            System.out.println("Durum: " + gecici.durum.getLabel());
            System.out.println("--------------------");

            gecici = gecici.next;
        }
    }
}

