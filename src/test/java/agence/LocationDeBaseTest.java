package agence;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Tests de LocationDeBase")
class LocationDeBaseTest {

    private static final double DELTA = 0.001;

    @Test
    @DisplayName("Le montant de base vient de la politique de tarif")
    void montantDeBase() {
        Facturable base = new LocationDeBase(new TarifEconomique(), 3);

        assertEquals(120.0, base.montant(), DELTA);
        assertEquals(3, base.nbJours());
    }

    @Test
    @DisplayName("Accepte un tarif ecrit en lambda")
    void accepteUneLambda() {
        Facturable base = new LocationDeBase(nbJours -> 10.0 * nbJours, 4);

        assertEquals(40.0, base.montant(), DELTA);
    }

    @Test
    @DisplayName("Refuse une politique absente ou une duree invalide")
    void refuseLesValeursInvalides() {
        assertThrows(IllegalArgumentException.class, () -> new LocationDeBase(null, 3));
        assertThrows(IllegalArgumentException.class, () -> new LocationDeBase(new TarifEconomique(), 0));
    }
}