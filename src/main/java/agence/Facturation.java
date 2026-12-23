package agence;

import java.util.Map;
import java.util.Set;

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

        Facturable facturable = new LocationDeBase(politique, location.getDureeJours());
        Set<OptionAssurance> options = location.getOptions();
        if (options.contains(OptionAssurance.VOL)) {
            facturable = new AssuranceVol(facturable);
        }
        if (options.contains(OptionAssurance.BRIS_DE_GLACE)) {
            facturable = new AssuranceBrisDeGlace(facturable);
        }
        if (options.contains(OptionAssurance.TOUS_RISQUES)) {
            facturable = new AssuranceTousRisques(facturable);
        }
        return facturable.montant();
}      }