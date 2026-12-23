package agence;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.Set;

@DisplayName("Tests de la facturation")
class FacturationTest {

    private static final double DELTA = 0.001;

    private final Facturation facturation = new Facturation(Map.of(
            Gamme.ECONOMIQUE, new TarifEconomique(),
            Gamme.STANDARD, new TarifStandard(),
            Gamme.LUXE, new TarifLuxe()));
    private final Client client = new Client(1, "Ali");

    private Location location(Gamme gamme, int nbJours, Set<OptionAssurance> options) {
        Vehicule v = new Vehicule("AB-123-CD", "Marque", "Modele", gamme);
        return Location.builder()
                .idLocation(1)
                .client(client)
                .vehicule(v)
                .dateDebut(LocalDate.of(2026, 12, 20))
                .dureeJours(nbJours)
                .options(options)
                .build();
    }

    @Test
    @DisplayName("Economique 3 jours = 120")
    void economique3Jours() {
        assertEquals(120.0, facturation.calculerMontant(location(Gamme.ECONOMIQUE, 3, Set.of())), DELTA);
    }

    @Test
    @DisplayName("Standard 7 jours = 441 (reduction de 10 %)")
    void standard7Jours() {
        assertEquals(441.0, facturation.calculerMontant(location(Gamme.STANDARD, 7, Set.of())), DELTA);
    }

    @Test
    @DisplayName("Luxe 5 jours = 637,5 (reduction de 15 %)")
    void luxe5Jours() {
        assertEquals(637.5, facturation.calculerMontant(location(Gamme.LUXE, 5, Set.of())), DELTA);
    }

    @Test
    @DisplayName("Economique 3 jours avec Vol et Bris de glace = 156")
    void assurancesCumulables() {
        assertEquals(156.0, facturation.calculerMontant(location(Gamme.ECONOMIQUE, 3, Set.of(OptionAssurance.VOL, OptionAssurance.BRIS_DE_GLACE))), DELTA);
    }

    @Test
    @DisplayName("Refuse une gamme sans tarif defini")
    void refuseUneGammeSansTarif() {
        Facturation sansLuxe = new Facturation(Map.of(Gamme.ECONOMIQUE, new TarifEconomique()));

        assertThrows(IllegalStateException.class,
                () -> sansLuxe.calculerMontant(location(Gamme.LUXE, 3, Set.of())));
    }

    @Test
    @DisplayName("Standard 7 jours avec les trois assurances = 441 + 27 x 7 = 630")
    void standardAvecToutesLesAssurances() {
        assertEquals(630.0, facturation.calculerMontant(location(Gamme.STANDARD, 7, Set.of(OptionAssurance.values()))), DELTA);
    }
}