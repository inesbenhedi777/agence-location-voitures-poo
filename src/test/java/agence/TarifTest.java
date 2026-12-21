package agence;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Tests des politiques de tarif")
class TarifTest {

    private static final double DELTA = 0.001;

    @Test
    @DisplayName("Economique 3 jours = 120")
    void economique3Jours() {
        assertEquals(120.0, new TarifEconomique().calculer(3), DELTA);
    }

    @Test
    @DisplayName("Standard 7 jours = 441 (reduction de 10 %)")
    void standard7Jours() {
        assertEquals(441.0, new TarifStandard().calculer(7), DELTA);
    }

    @Test
    @DisplayName("Standard 6 jours = 420 (pas encore de reduction)")
    void standard6JoursSansReduction() {
        assertEquals(420.0, new TarifStandard().calculer(6), DELTA);
    }

    @Test
    @DisplayName("Luxe 5 jours = 637,5 (reduction de 15 %)")
    void luxe5Jours() {
        assertEquals(637.5, new TarifLuxe().calculer(5), DELTA);
    }

    @Test
    @DisplayName("Luxe 4 jours = 600 (pas encore de reduction)")
    void luxe4JoursSansReduction() {
        assertEquals(600.0, new TarifLuxe().calculer(4), DELTA);
    }
}