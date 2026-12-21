package agence;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("TarifEconomique")
class TarifEconomiqueTest {

    private static final double PRECISION = 0.001;
    private final PolitiqueTarif tarif = new TarifEconomique();

    @Test
    @DisplayName("40 par jour")
    void quaranteParJour() {
        assertEquals(40.0, tarif.calculer(1), PRECISION);
        assertEquals(120.0, tarif.calculer(3), PRECISION);
    }

    @Test
    @DisplayName("pas de remise, meme pour une longue duree")
    void pasDeRemise() {
        assertEquals(1200.0, tarif.calculer(30), PRECISION, "30 jours x 40, sans remise");
}}
