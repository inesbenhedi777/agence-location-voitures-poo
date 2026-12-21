package agence;

public class TarifStandard implements PolitiqueTarif {

    private static final double PRIX_PAR_JOUR = 70.0;
    private static final int SEUIL_REDUCTION = 7;
    private static final double COEFFICIENT_REDUCTION = 0.90;

    @Override
    public double calculer(int nbJours) {
        double montant = PRIX_PAR_JOUR * nbJours;
        if (nbJours >= SEUIL_REDUCTION) {
            montant = montant * COEFFICIENT_REDUCTION;
        }
        return montant;
    }
}