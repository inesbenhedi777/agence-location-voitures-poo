package agence;

public class TarifEconomique implements PolitiqueTarif {

    private static final double PRIX_PAR_JOUR = 40.0;

    @Override
    public double calculer(int nbJours) {
        return PRIX_PAR_JOUR * nbJours;
    }
}