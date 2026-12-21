package agence;

import java.util.Map;

public class Facturation {

    private final Map<Gamme, PolitiqueTarif> tarifs;

    public Facturation(Map<Gamme, PolitiqueTarif> tarifs) {
        this.tarifs = Map.copyOf(tarifs);
    }

    public double calculerMontant(Location location) {
        int nbJours = location.getNbJours();
        Gamme gamme = location.getVehicule().getGamme();

        // Prix de la location : on demande a la politique de la gamme (plus de switch)
        PolitiqueTarif politique = tarifs.get(gamme);
        if (politique == null) {
            throw new IllegalStateException("Aucun tarif defini pour la gamme " + gamme);
        }
        double montant = politique.calculer(nbJours);

        // Assurances au jour (toujours des if, on s'en occupe a l'etape 4)
        if (location.avecVol()) {
            montant += 8.0 * nbJours;
        }
        if (location.avecBrisDeGlace()) {
            montant += 4.0 * nbJours;
        }
        if (location.avecTousRisques()) {
            montant += 15.0 * nbJours;
        }
        return montant;
    }
}