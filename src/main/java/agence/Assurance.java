package agence;

public abstract class Assurance implements Facturable {

    private final Facturable enveloppe;

    protected Assurance(Facturable enveloppe) {
        if (enveloppe == null) {
            throw new IllegalArgumentException("L'element a assurer est obligatoire");
        }
        this.enveloppe = enveloppe;
    }

    protected abstract double prixParJour();

    @Override
    public double montant() {
        return enveloppe.montant() + prixParJour() * enveloppe.nbJours();
    }

    @Override
    public int nbJours() {
        return enveloppe.nbJours();
    }
}