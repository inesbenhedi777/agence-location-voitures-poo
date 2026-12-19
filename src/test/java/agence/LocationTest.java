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

        System.out.println("\n========== PREPARATION DU TEST ==========");

        client = new Client(1, "Ben Ali");
        vehicule = new Vehicule("AB-123-CD", "Renault", "Clio", Gamme.ECONOMIQUE);
        debut = LocalDate.of(2026, 12, 20);

        System.out.println("Client cree : Ben Ali");
        System.out.println("Vehicule cree : Renault Clio");
        System.out.println("Date de debut : " + debut);
        System.out.println("Preparation terminee !");
    }

    // Test 1 : Vérifier la création d'une location valide
    @Test
    @DisplayName("cree une location valide")
    void creeUneLocationValide() {

        System.out.println("\n[TEST 1] CREATION D'UNE LOCATION VALIDE");

        Location l = new Location(1, client, vehicule, debut, 3,
                Set.of(OptionAssurance.VOL));

        System.out.println("Location creee avec succes !");
        System.out.println("ID location : " + l.getIdLocation());
        System.out.println("Duree : " + l.getDureeJours() + " jours");
        System.out.println("Vehicule : " + l.getVehicule());
        System.out.println("Options : " + l.getOptions());

        // Vérifier que l'identifiant est correct
        assertEquals(1, l.getIdLocation());

        // Vérifier que la durée est conservée
        assertEquals(3, l.getDureeJours(), "La duree doit etre conservee");

        // Vérifier que le véhicule est bien celui fourni
        assertSame(vehicule, l.getVehicule());

        // Vérifier que l'assurance VOL est conservée
        assertTrue(l.getOptions().contains(OptionAssurance.VOL),
                "L'assurance choisie doit etre conservee");

        System.out.println("RESULTAT : Location valide, toutes les vérifications sont réussies !");
    }

    // Test 2 : Vérifier le refus d'une durée invalide
    @Test
    @DisplayName("refuse une duree de 0 jour ou moins")
    void refuseDureeInvalide() {

        System.out.println("\n[TEST 2] VERIFICATION DE LA DUREE");

        System.out.println("Tentative de création avec une durée de 0 jour...");

        assertThrows(IllegalArgumentException.class,
                () -> new Location(1, client, vehicule, debut, 0, Set.of()),
                "Une duree de 0 jour doit etre refusee");

        System.out.println("OK : La durée de 0 jour est refusée.");

        System.out.println("Tentative de création avec une durée de -2 jours...");

        assertThrows(IllegalArgumentException.class,
                () -> new Location(1, client, vehicule, debut, -2, Set.of()),
                "Une duree negative doit etre refusee");

        System.out.println("OK : La durée négative est refusée.");

        System.out.println("RESULTAT : Les durées invalides sont correctement refusées !");
    }

    // Test 3 : Vérifier le refus des données obligatoires absentes
    @Test
    @DisplayName("refuse client, vehicule, date ou options absents")
    void refuseDonneesAbsentes() {

        System.out.println("\n[TEST 3] VERIFICATION DES DONNEES OBLIGATOIRES");

        // Vérifier le refus d'un client null
        System.out.println("Test avec un client absent...");
        assertThrows(IllegalArgumentException.class,
                () -> new Location(1, null, vehicule, debut, 3, Set.of()));
        System.out.println("OK : Client absent refusé.");

        // Vérifier le refus d'un véhicule null
        System.out.println("Test avec un véhicule absent...");
        assertThrows(IllegalArgumentException.class,
                () -> new Location(1, client, null, debut, 3, Set.of()));
        System.out.println("OK : Véhicule absent refusé.");

        // Vérifier le refus d'une date null
        System.out.println("Test avec une date absente...");
        assertThrows(IllegalArgumentException.class,
                () -> new Location(1, client, vehicule, null, 3, Set.of()));
        System.out.println("OK : Date absente refusée.");

        // Vérifier le refus des options null
        System.out.println("Test avec des options absentes...");
        assertThrows(IllegalArgumentException.class,
                () -> new Location(1, client, vehicule, debut, 3, null));
        System.out.println("OK : Options absentes refusées.");

        System.out.println("RESULTAT : Toutes les données obligatoires sont vérifiées !");
    }
}
