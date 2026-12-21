package agence;

public class TarifLuxe implements PolitiqueTarif {

    private static final double PRIX_PAR_JOUR = 150.0;
    private static final int SEUIL_REDUCTION = 5;
    private static final double COEFFICIENT_REDUCTION = 0.85;

    @Override
    public double calculer(int nbJours) {
        double montant = PRIX_PAR_JOUR * nbJours;
        if (nbJours >= SEUIL_REDUCTION) {
            montant = montant * COEFFICIENT_REDUCTION;
        }
        return montant;
    }
}