package airbridge.datastructures;

import airbridge.model.PassengerNode;

// Bir ucusa ait yolculari tutan tek yonlu bagli liste
public class PassengerLinkedList {
    private PassengerNode head;

    public PassengerLinkedList() {
        this.head = null;
    }

    // Yeni yolcuyu listenin sonuna ekler
    public void addPassenger(String passengerId, String fullName, String ticketNumber, String seatNumber, String flightCode) {
        PassengerNode yeniYolcu = new PassengerNode(passengerId, fullName, ticketNumber, seatNumber, flightCode);

        // liste bossa ilk yolcu head olur
        if (head == null) {
            head = yeniYolcu;
            return;
        }

        // son dugume kadar ilerle
        PassengerNode gecici = head;
        while (gecici.next != null) {
            gecici = gecici.next;
        }
        gecici.next = yeniYolcu;
    }

    // TC/pasaport no veya bilet no ile yolcuyu bulup listeden koparir
    public boolean removePassenger(String aranan) {
        if (head == null) {
            return false;
        }

        // silinecek yolcu head ise head'i bir sonrakine kaydir
        if (head.passengerId.equals(aranan) || head.ticketNumber.equals(aranan)) {
            head = head.next;
            return true;
        }

        // bir onceki dugumu tutarak ilerle ki baglantiyi atlatabilelim
        PassengerNode onceki = head;
        while (onceki.next != null) {
            PassengerNode simdiki = onceki.next;
            if (simdiki.passengerId.equals(aranan) || simdiki.ticketNumber.equals(aranan)) {
                onceki.next = simdiki.next;
                return true;
            }
            onceki = simdiki;
        }

        return false; // yolcu bulunamadi
    }

    // Ucustaki tum yolculari alt alta ekrana yazdirir
    public void displayPassengers() {
        if (head == null) {
            System.out.println("Bu ucusa kayitli yolcu bulunmamaktadir.");
            return;
        }

        PassengerNode gecici = head;
        int sira = 1;
        while (gecici != null) {
            System.out.println(sira + ") " + gecici.fullName
                    + " | TC/Pasaport: " + gecici.passengerId
                    + " | Bilet: " + gecici.ticketNumber
                    + " | Koltuk: " + gecici.seatNumber
                    + " | Ucus: " + gecici.flightCode);
            gecici = gecici.next;
            sira++;
        }
    }
}
