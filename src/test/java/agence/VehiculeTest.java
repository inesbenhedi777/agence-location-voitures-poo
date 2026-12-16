
package agence;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Tests de la classe Vehicule")
class VehiculeTest {

    @Test
    @DisplayName("Un nouveau vehicule est disponible")
    void nouveauVehicule_estDisponible() {
        System.out.println("\n--- TEST 1 : Nouveau vehicule ---");

        Vehicule v = new Vehicule("AB-123-CD", "Renault", "Clio", Gamme.ECONOMIQUE);

        assertTrue(v.estDisponible(), "Un vehicule neuf doit etre disponible");

        System.out.println("Vehicule cree : Renault Clio");
        System.out.println("Disponibilite : " + v.estDisponible());
        System.out.println("RESULTAT : SUCCES - Le vehicule est disponible.");
    }

    @Test
    @DisplayName("Refuse une immatriculation vide")
    void refuseImmatriculationVide() {
        System.out.println("\n--- TEST 2 : Immatriculation vide ---");

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> new Vehicule(" ", "Renault", "Clio", Gamme.ECONOMIQUE)
        );

        assertEquals("L'immatriculation est obligatoire", e.getMessage());

        System.out.println("Immatriculation invalide detectee.");
        System.out.println("Message : " + e.getMessage());
        System.out.println("RESULTAT : SUCCES - Le vehicule invalide est refuse.");
    }

    @Test
    @DisplayName("Refuse une marque ou un modele manquant")
    void refuseMarqueOuModeleManquants() {
        System.out.println("\n--- TEST 3 : Marque ou modele manquant ---");

        assertThrows(
                IllegalArgumentException.class,
                () -> new Vehicule("AB-123-CD", null, "Clio", Gamme.ECONOMIQUE)
        );
        System.out.println("Marque absente : vehicule refuse.");

        assertThrows(
                IllegalArgumentException.class,
                () -> new Vehicule("AB-123-CD", "Renault", "", Gamme.ECONOMIQUE)
        );
        System.out.println("Modele vide : vehicule refuse.");

        System.out.println("RESULTAT : SUCCES - Les deux cas invalides sont refuses.");
    }

    @Test
    @DisplayName("Refuse une gamme absente")
    void refuseGammeAbsente() {
        System.out.println("\n--- TEST 4 : Gamme absente ---");

        assertThrows(
                IllegalArgumentException.class,
                () -> new Vehicule("AB-123-CD", "Renault", "Clio", null)
        );

        System.out.println("Gamme absente detectee.");
        System.out.println("RESULTAT : SUCCES - Le vehicule sans gamme est refuse.");
    }

    @Test
    @DisplayName("Marquer loue puis disponible change la disponibilite")
    void changeLaDisponibilite() {
        System.out.println("\n--- TEST 5 : Changement de disponibilite ---");

        Vehicule v = new Vehicule("AB-123-CD", "Renault", "Clio", Gamme.ECONOMIQUE);

        System.out.println("Disponibilite initiale : " + v.estDisponible());

        v.marquerLoue();
        assertFalse(v.estDisponible());

        System.out.println("Apres location : " + v.estDisponible());

        v.marquerDisponible();
        assertTrue(v.estDisponible());

        System.out.println("Apres retour : " + v.estDisponible());
        System.out.println("RESULTAT : SUCCES - La disponibilite change correctement.");
    }
}
