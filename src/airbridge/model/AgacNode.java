package airbridge.model;

public class AgacNode {

    public UcusNode ucus;
    public AgacNode sol;
    public AgacNode sag;

    public AgacNode(UcusNode ucus) {

        this.ucus = ucus;
        this.sol = null;
        this.sag = null;
    }
}
