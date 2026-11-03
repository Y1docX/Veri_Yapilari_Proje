package airbridge.model;

// Bir pistin o anki durumu
public enum RunwayStatus {
    MUSAIT("Müsait"),
    DOLU("Dolu"),
    BAKIMDA("Bakımda");

    private final String label;

    RunwayStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
