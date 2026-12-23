package agence;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Location")
class LocationTest {

    private Client client;
    private Vehicule vehicule;
    private LocalDate debut;

    @BeforeEach
    void preparer() {
        client = new Client(1, "Ben Ali");
        vehicule = new Vehicule("AB-123-CD", "Renault", "Clio", Gamme.ECONOMIQUE);
        debut = LocalDate.of(2026, 12, 20);
    }

    private Location.Builder locationValide() {
        return Location.builder()
                .idLocation(1)
                .client(client)
                .vehicule(vehicule)
                .dateDebut(debut)
                .dureeJours(3);
    }

    @Test
    @DisplayName("cree une location valide")
    void creeUneLocationValide() {
        Location l = locationValide().options(Set.of(OptionAssurance.VOL)).build();

        assertEquals(1, l.getIdLocation());
        assertEquals(3, l.getDureeJours(), "La duree doit etre conservee");
        assertSame(vehicule, l.getVehicule());
        assertTrue(l.getOptions().contains(OptionAssurance.VOL), "L'assurance choisie doit etre conservee");
    }

    @Test
    @DisplayName("refuse une duree de 0 jour ou moins")
    void refuseDureeInvalide() {
        assertThrows(IllegalArgumentException.class,
                () -> locationValide().dureeJours(0).build(),
                "Une duree de 0 jour doit etre refusee");
        assertThrows(IllegalArgumentException.class,
                () -> locationValide().dureeJours(-2).build(),
                "Une duree negative doit etre refusee");
    }

    @Test
    @DisplayName("refuse client, vehicule, date ou options absents")
    void refuseDonneesAbsentes() {
        assertThrows(IllegalArgumentException.class, () -> locationValide().client(null).build());
        assertThrows(IllegalArgumentException.class, () -> locationValide().vehicule(null).build());
        assertThrows(IllegalArgumentException.class, () -> locationValide().dateDebut(null).build());
        assertThrows(IllegalArgumentException.class, () -> locationValide().options(null).build());
    }
}