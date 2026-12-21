package agence;

public class AssuranceVol extends Assurance {

    public AssuranceVol(Facturable enveloppe) {
        super(enveloppe);
    }

    @Override
    protected double prixParJour() {
        return 8.0;
    }
}