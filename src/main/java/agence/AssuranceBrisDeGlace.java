package agence;

public class AssuranceBrisDeGlace extends Assurance {

    public AssuranceBrisDeGlace(Facturable enveloppe) {
        super(enveloppe);
    }

    @Override
    protected double prixParJour() {
        return 4.0;
    }
}