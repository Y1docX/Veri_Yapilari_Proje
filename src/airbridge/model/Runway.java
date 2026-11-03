package airbridge.model;

// Havalimanindaki tek bir pisti temsil eder
public class Runway {
    public int runwayId;
    public String runwayCode;        // ornek: Pist-01L
    public RunwayStatus status;
    public String currentFlightCode; // pist doluysa uzerindeki ucusun kodu

    public Runway(int runwayId, String runwayCode) {
        this.runwayId = runwayId;
        this.runwayCode = runwayCode;
        this.status = RunwayStatus.MUSAIT;  // yeni pist baslangicta bos
        this.currentFlightCode = "YOK";
    }
}
