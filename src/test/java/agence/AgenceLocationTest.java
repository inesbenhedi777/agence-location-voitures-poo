
package agence;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Agence : louer et restituer")
class AgenceLocationTest {

    private Agence agence;
    private Client client;
    private final LocalDate debut = LocalDate.of(2026, 12, 20);


    @BeforeEach
    void preparer() throws VehiculeDejaEnregistreException {

        agence = new Agence();

        agence.enregistrerVehicule(
                "AB-123-CD", "Renault", "Clio", Gamme.ECONOMIQUE);

        client = new Client(1, "Ali");

        System.out.println("Agence initialisée.");
        System.out.println("Véhicule enregistré : Renault Clio");
        System.out.println("Client : Ali");
        System.out.println("Date de début : " + debut);
    }

    @Test
    @DisplayName("louer rend le vehicule indisponible")
    void louer_rendLeVehiculeIndisponible() throws Exception {

        System.out.println("\n[TEST 1] LOCATION D'UN VEHICULE");

        System.out.println("Le client Ali demande le véhicule AB-123-CD.");

        Location l = agence.louer(client, "AB-123-CD", debut, 3, Set.of());

        System.out.println("Location effectuée !");
        System.out.println("Numéro de location : " + l.getIdLocation());

        assertEquals(1, l.getIdLocation());

        System.out.println("Vérification de l'identifiant réussie.");

        assertFalse(l.getVehicule().estDisponible());

        System.out.println("Le véhicule est maintenant indisponible.");
        System.out.println("RESULTAT : Test réussi !");
    }

    @Test
    @DisplayName("louer refuse un vehicule inconnu")
    void louer_refuseVehiculeIntrouvable() {

        System.out.println("\n[TEST 2] VEHICULE INTROUVABLE");

        System.out.println("Tentative de location de ZZ-999-ZZ...");

        assertThrows(VehiculeIntrouvableException.class,
                () -> agence.louer(client, "ZZ-999-ZZ", debut, 3, Set.of()));

        System.out.println("Erreur détectée : véhicule introuvable.");
        System.out.println("RESULTAT : Location correctement refusée !");
    }

    @Test
    @DisplayName("louer refuse un vehicule deja loue")
    void louer_refuseVehiculeDejaLoue() throws Exception {

        System.out.println("\n[TEST 3] VEHICULE DEJA LOUE");

        System.out.println("Première location du véhicule AB-123-CD...");

        agence.louer(client, "AB-123-CD", debut, 3, Set.of());

        System.out.println("Le véhicule est déjà loué.");
        System.out.println("Tentative d'une deuxième location...");

        assertThrows(VehiculeIndisponibleException.class,
                () -> agence.louer(client, "AB-123-CD", debut, 2, Set.of()));

        System.out.println("Erreur détectée : véhicule indisponible.");
        System.out.println("RESULTAT : Deuxième location refusée !");
    }

    @Test
    @DisplayName("une location invalide ne bloque pas le vehicule")
    void louer_dureeInvalide_laisseLeVehiculeDisponible() throws Exception {

        System.out.println("\n[TEST 4] DUREE DE LOCATION INVALIDE");

        System.out.println("Tentative de location avec 0 jour...");

        assertThrows(IllegalArgumentException.class,
                () -> agence.louer(client, "AB-123-CD", debut, 0, Set.of()));

        System.out.println("La durée invalide est correctement refusée.");

        System.out.println("Nouvelle tentative avec 3 jours...");

        assertDoesNotThrow(
                () -> agence.louer(client, "AB-123-CD", debut, 3, Set.of()));

        System.out.println("La nouvelle location est acceptée.");
        System.out.println("RESULTAT : Une demande invalide ne bloque pas le véhicule !");
    }

    @Test
    @DisplayName("restituer rend la location et libere le vehicule")
    void restituer_libereLeVehicule() throws Exception {

        System.out.println("\n[TEST 5] RESTITUTION D'UN VEHICULE");

        System.out.println("Location du véhicule AB-123-CD...");

        Location louee = agence.louer(client, "AB-123-CD", debut, 3, Set.of());

        System.out.println("Location effectuée.");
        System.out.println("Restitution du véhicule...");

        Location rendue = agence.restituer("AB-123-CD");

        System.out.println("Véhicule restitué.");

        assertSame(louee, rendue);

        System.out.println("La location restituée correspond à la location initiale.");


        assertTrue(rendue.getVehicule().estDisponible());

        System.out.println("Le véhicule est de nouveau disponible.");


        assertDoesNotThrow(
                () -> agence.louer(client, "AB-123-CD", debut, 2, Set.of()));

        System.out.println("Une nouvelle location est possible.");
        System.out.println("RESULTAT : Restitution réussie !");
    }


    @Test
    @DisplayName("restituer refuse un vehicule qui n'est pas loue")
    void restituer_refuseVehiculeNonLoue() {

        System.out.println("\n[TEST 6] RESTITUTION D'UN VEHICULE NON LOUE");

        System.out.println("Tentative de restitution de AB-123-CD...");
        System.out.println("Ce véhicule n'a jamais été loué.");

        assertThrows(VehiculeNonLoueException.class,
                () -> agence.restituer("AB-123-CD"));

        System.out.println("Erreur détectée : véhicule non loué.");
        System.out.println("RESULTAT : Restitution correctement refusée !");
    }


    @Test
    @DisplayName("restituer refuse un vehicule inconnu")
    void restituer_refuseVehiculeIntrouvable() {

        System.out.println("\n[TEST 7] RESTITUTION D'UN VEHICULE INCONNU");

        System.out.println("Tentative de restitution de ZZ-999-ZZ...");

        assertThrows(VehiculeIntrouvableException.class,
                () -> agence.restituer("ZZ-999-ZZ"));

        System.out.println("Erreur détectée : véhicule introuvable.");
        System.out.println("RESULTAT : Restitution correctement refusée !");
    }


    @Test
    @DisplayName("toutes les erreurs metier sont des AgenceException")
    void lesErreursMetierSontDesAgenceException() {

        System.out.println("\n[TEST] VERIFICATION DES EXCEPTIONS METIER");

        // Cas 1 : Restitution d'un véhicule inconnu
        System.out.println("\nTentative de restitution d'un véhicule inconnu : ZZ-999-ZZ...");

        assertThrows(AgenceException.class,
                () -> agence.restituer("ZZ-999-ZZ"));

        System.out.println("OK : L'erreur véhicule introuvable est une AgenceException.");

        // Cas 2 : Restitution d'un véhicule qui n'est pas loué
        System.out.println("\nTentative de restitution d'un véhicule non loué : AB-123-CD...");

        assertThrows(AgenceException.class,
                () -> agence.restituer("AB-123-CD"));

        System.out.println("OK : L'erreur véhicule non loué est une AgenceException.");

        System.out.println("\nRESULTAT : Toutes les erreurs métier héritent de AgenceException !");
    }


}
