package airbridge.model;

public enum PistDurumu {
    MUSAIT("Musait"),
    DOLU("Dolu"),
    BAKIMDA("Bakimda");

    private final String label;

    PistDurumu(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
