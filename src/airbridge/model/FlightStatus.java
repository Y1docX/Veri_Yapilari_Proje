package airbridge.model;

public enum FlightStatus {
    ZAMANINDA("Zamanında"),
    GECIKMELI("Gecikmeli (Rötar)"),
    IPTAL("İptal Edildi"),
    HAVADA("Havada"),
    INDI("İniş Yaptı");

    private final String label;

    FlightStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}