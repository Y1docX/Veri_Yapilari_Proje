package airbridge.datastructures;

import airbridge.model.AgacNode;
import airbridge.model.UcusNode;

public class UcusAgaci {

    private AgacNode kok;

    public UcusAgaci() {
        kok = null;
    }
    public void ekle(UcusNode ucus) {

    AgacNode yeni = new AgacNode(ucus);

    if (kok == null) {
        kok = yeni;
        return;
    }

    AgacNode gecici = kok;

    while (true) {

        if (ucus.kalkisSaati.compareTo(gecici.ucus.kalkisSaati) < 0) {

            if (gecici.sol == null) {
                gecici.sol = yeni;
                return;
            }

            gecici = gecici.sol;

        } else {

            if (gecici.sag == null) {
                gecici.sag = yeni;
                return;
            }

            gecici = gecici.sag;
        }
    }
}
public void saateGoreSirala() {

    inorder(kok);
}

private void inorder(AgacNode dugum) {

    if (dugum == null) {
        return;
    }

    inorder(dugum.sol);

    System.out.println(dugum.ucus.ucusKodu + " - "
            + dugum.ucus.kalkisSaati);

    inorder(dugum.sag);
}

public AgacNode getKok() {
        return kok;
    }
}