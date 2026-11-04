package airbridge.model;

import airbridge.datastructures.PassengerLinkedList;

public class UcusNode {

   public String ucusKodu;
    String ucakId;
    String havayolu;
    String kalkisYeri;
    String varisYeri;
    String tarih;
    String kalkisSaati;
    String varisSaati;

    public FlightStatus durum;
    PassengerLinkedList yolcular;
    public UcusNode next;

public UcusNode(String ucusKodu, String ucakId,
                String havayolu, String kalkisYeri,
                String varisYeri, String tarih,
                String kalkisSaati, String varisSaati) {

    this.ucusKodu = ucusKodu;
    this.ucakId = ucakId;
    this.havayolu = havayolu;
    this.kalkisYeri = kalkisYeri;
    this.varisYeri = varisYeri;
    this.tarih = tarih;
    this.kalkisSaati = kalkisSaati;
    this.varisSaati = varisSaati;

    this.durum = FlightStatus.ZAMANINDA;
    this.yolcular = new PassengerLinkedList();
    this.next = null;
    }
}
