package airbridge.datastructures;

import airbridge.model.Runway;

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
}
