package agence;

public class AssuranceTousRisques extends Assurance {

    public AssuranceTousRisques(Facturable enveloppe) {
        super(enveloppe);
    }

    @Override
    protected double prixParJour() {
        return 15.0;
    }
}