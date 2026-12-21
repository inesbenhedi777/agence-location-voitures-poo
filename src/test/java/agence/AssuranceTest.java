package agence;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Tests des assurances (Decorator)")
class AssuranceTest {

    private static final double DELTA = 0.001;

    private Facturable economique3Jours() {
        return new LocationDeBase(new TarifEconomique(), 3);
    }

    @Test
    @DisplayName("Une assurance ajoute son prix par jour : 120 + 8 x 3 = 144")
    void uneSeuleAssurance() {
        Facturable f = new AssuranceVol(economique3Jours());

        assertEquals(144.0, f.montant(), DELTA);
        assertEquals(3, f.nbJours());
    }

    @Test
    @DisplayName("Vol + Bris de glace cumules : 120 + (8 + 4) x 3 = 156")
    void deuxAssurancesCumulees() {
        Facturable f = new AssuranceBrisDeGlace(new AssuranceVol(economique3Jours()));

        assertEquals(156.0, f.montant(), DELTA);
    }

    @Test
    @DisplayName("L'ordre des decorateurs ne change pas le montant")
    void ordreIndifferent() {
        Facturable volPuisBris = new AssuranceBrisDeGlace(new AssuranceVol(economique3Jours()));
        Facturable brisPuisVol = new AssuranceVol(new AssuranceBrisDeGlace(economique3Jours()));

        assertEquals(volPuisBris.montant(), brisPuisVol.montant(), DELTA);
    }

    @Test
    @DisplayName("Les trois assurances cumulees : 120 + (8 + 4 + 15) x 3 = 201")
    void lesTroisAssurances() {
        Facturable f = new AssuranceTousRisques(
                new AssuranceBrisDeGlace(new AssuranceVol(economique3Jours())));

        assertEquals(201.0, f.montant(), DELTA);
    }

    @Test
    @DisplayName("Refuse d'assurer un element absent")
    void refuseUnElementAbsent() {
        assertThrows(IllegalArgumentException.class, () -> new AssuranceVol(null));
    }
}