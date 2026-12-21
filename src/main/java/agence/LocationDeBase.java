package agence;

public class LocationDeBase implements Facturable {

    private final PolitiqueTarif politique;
    private final int nbJours;

    public LocationDeBase(PolitiqueTarif politique, int nbJours) {
        if (politique == null) {
            throw new IllegalArgumentException("La politique de tarif est obligatoire");
        }
        if (nbJours <= 0) {
            throw new IllegalArgumentException("La duree doit etre d'au moins 1 jour");
        }
        this.politique = politique;
        this.nbJours = nbJours;
    }

    @Override
    public double montant() {
        return politique.calculer(nbJours);
    }

    @Override
    public int nbJours() {
        return nbJours;
    }
}
