package airbridge.model;

// Yolcu bagli listesindeki her bir dugum (tek yonlu)
public class PassengerNode {
    public String passengerId;   // TC kimlik no veya pasaport no
    public String fullName;
    public String ticketNumber;
    public String seatNumber;
    public String flightCode;    // yolcunun bagli oldugu ucusun kodu
    public PassengerNode next;   // listedeki bir sonraki yolcu

    public PassengerNode(String passengerId, String fullName, String ticketNumber, String seatNumber, String flightCode) {
        this.passengerId = passengerId;
        this.fullName = fullName;
        this.ticketNumber = ticketNumber;
        this.seatNumber = seatNumber;
        this.flightCode = flightCode;
        this.next = null; // yeni dugum olusturuldugunda henuz kimseye baglanmadi
    }
}
