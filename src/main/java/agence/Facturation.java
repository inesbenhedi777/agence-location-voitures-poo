package agence;

import java.util.Map;

public class Facturation {

    private final Map<Gamme, PolitiqueTarif> tarifs;

    public Facturation(Map<Gamme, PolitiqueTarif> tarifs) {
        this.tarifs = Map.copyOf(tarifs);
    }

    public double calculerMontant(Location location) {
        Gamme gamme = location.getVehicule().getGamme();

        PolitiqueTarif politique = tarifs.get(gamme);
        if (politique == null) {
            throw new IllegalStateException("Aucun tarif defini pour la gamme " + gamme);
        }

        // On part de la location de base, puis on l'enveloppe avec chaque assurance choisie
        Facturable facturable = new LocationDeBase(politique, location.getNbJours());
        if (location.avecVol()) {
            facturable = new AssuranceVol(facturable);
        }
        if (location.avecBrisDeGlace()) {
            facturable = new AssuranceBrisDeGlace(facturable);
        }
        if (location.avecTousRisques()) {
            facturable = new AssuranceTousRisques(facturable);
        }
        return facturable.montant();
    }
}