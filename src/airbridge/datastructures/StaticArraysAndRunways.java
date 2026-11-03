package airbridge.datastructures;

import airbridge.model.Runway;
import airbridge.model.RunwayStatus;

// Proje formundaki sabit diziler (Array) ve pist yonetimi
public class StaticArraysAndRunways {
    // ucus eklerken kullanicinin sececegi sabit veriler
    public String[] airlines = {"Turk Hava Yollari", "Pegasus", "AJet", "SunExpress"};
    public String[] airports = {"IST - Istanbul", "ESB - Ankara", "ADB - Izmir", "MLX - Malatya", "AYT - Antalya"};
    public String[] aircraftIds = {"TC-JRO", "TC-NBI", "TC-JHK", "TC-SNN", "TC-LAE"};
    public String[] timeSlots = {"06:00", "08:30", "12:00", "14:30", "18:00", "21:45", "23:15"};

    // havalimanindaki pistleri tutan sabit boyutlu dizi
    private Runway[] runways;

    public StaticArraysAndRunways(int totalRunways) {
        runways = new Runway[totalRunways];

        // pistleri Pist-1, Pist-2 ... seklinde olusturup diziye yerlestir
        for (int i = 0; i < runways.length; i++) {
            runways[i] = new Runway(i + 1, "Pist-" + (i + 1));
        }
    }

    // tum pistlerin durumunu alt alta ekrana yazdirir
    public void displayRunways() {
        System.out.println("\n-- Pist Durumlari --");
        for (int i = 0; i < runways.length; i++) {
            System.out.println(runways[i].runwayId + ") " + runways[i].runwayCode
                    + " | Durum: " + runways[i].status.getLabel()
                    + " | Ucus: " + runways[i].currentFlightCode);
        }
    }

    // pist numarasina gore pisti bulup durumunu ve uzerindeki ucusu gunceller
    public boolean updateRunwayStatus(int runwayId, RunwayStatus newStatus, String flightCode) {
        for (int i = 0; i < runways.length; i++) {
            if (runways[i].runwayId == runwayId) {
                // bakimdaki pisti once musait yapmadan dolu yapamayiz
                if (runways[i].status == RunwayStatus.BAKIMDA && newStatus == RunwayStatus.DOLU) {
                    return false;
                }

                runways[i].status = newStatus;
                if (newStatus == RunwayStatus.DOLU) {
                    runways[i].currentFlightCode = flightCode;
                } else {
                    runways[i].currentFlightCode = "YOK"; // pist bossa uzerinde ucus kalmaz
                }
                return true;
            }
        }
        return false; // boyle bir pist yok
    }

    // ucus eklerken kullaniciya sectirmek icin havalimanlarini yazdirir
    public void displayAvailableAirports() {
        System.out.println("\n-- Havalimanlari --");
        for (int i = 0; i < airports.length; i++) {
            System.out.println((i + 1) + ") " + airports[i]);
        }
    }

    // havayolu sirketlerini yazdirir
    public void displayAirlines() {
        System.out.println("\n-- Havayolu Sirketleri --");
        for (int i = 0; i < airlines.length; i++) {
            System.out.println((i + 1) + ") " + airlines[i]);
        }
    }

    // kayitli ucak ID'lerini yazdirir
    public void displayAircraftIds() {
        System.out.println("\n-- Ucak ID'leri --");
        for (int i = 0; i < aircraftIds.length; i++) {
            System.out.println((i + 1) + ") " + aircraftIds[i]);
        }
    }
}
