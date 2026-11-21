
package airbridge.datastructures;

import airbridge.DosyaYoneticisi;
import airbridge.model.FlightStatus;
import airbridge.model.UcusNode;

public class UcusBagliListe {

    private UcusNode head;

    public UcusBagliListe() {
        head = null;
    }

    public void ucusEkle(UcusNode yeniUcus) {

    if (head == null) {
        head = yeniUcus;
    } else {
        UcusNode gecici = head;

        while (gecici.next != null) {
            gecici = gecici.next;
        }

        gecici.next = yeniUcus;
    }

    String satir = yeniUcus.ucusKodu + ";" +
                   yeniUcus.ucakId + ";" +
                   yeniUcus.havayolu + ";" +
                   yeniUcus.kalkisYeri + ";" +
                   yeniUcus.varisYeri + ";" +
                   yeniUcus.tarih + ";" +
                   yeniUcus.kalkisSaati + ";" +
                   yeniUcus.varisSaati + ";" +
                   yeniUcus.durum.name();

    DosyaYoneticisi.dosyayaSatirYaz("ucuslar.abg", satir);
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

    
public boolean ucusSil(String ucusKodu) {

    if (head == null) {
        return false;
    }

    if (head.ucusKodu.equals(ucusKodu)) {
        head = head.next;
        return true;
    }

    UcusNode gecici = head;

    while (gecici.next != null) {

        if (gecici.next.ucusKodu.equals(ucusKodu)) {
            gecici.next = gecici.next.next;
            return true;
        }

        gecici = gecici.next;
    }

    return false;
}

public boolean durumGuncelle(String ucusKodu, FlightStatus yeniDurum) {

    UcusNode gecici = head;

    while (gecici != null) {

        if (gecici.ucusKodu.equals(ucusKodu)) {
            gecici.durum = yeniDurum;
            return true;
        }

        gecici = gecici.next;
    }

    return false;
}
public void ucuslariKaydet() {
    String tumVeriler = "";
    UcusNode gecici = head;

    while (gecici != null) {
        tumVeriler += gecici.ucusKodu + ";" +
                      gecici.ucakId + ";" +
                      gecici.havayolu + ";" +
                      gecici.kalkisYeri + ";" +
                      gecici.varisYeri + ";" +
                      gecici.tarih + ";" +
                      gecici.kalkisSaati + ";" +
                      gecici.varisSaati + ";" +
                      gecici.durum.name() + "\n";

        gecici = gecici.next;
    }

    DosyaYoneticisi.ucuslariDosyayaKaydet(tumVeriler);
}
}
