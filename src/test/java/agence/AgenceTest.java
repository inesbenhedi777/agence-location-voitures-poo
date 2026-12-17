
package agence;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Tests de la classe Agence")
class AgenceTest {

    @Test
    @DisplayName("Enregistre correctement un véhicule")
    void enregistrerVehicule_ajouteLeVehicule() throws VehiculeDejaEnregistreException {

        System.out.println("TEST 1 : Enregistrement d'un vehicule");

        // Création d'une nouvelle agence
        Agence agence = new Agence();

        // Enregistrement d'un véhicule dans l'agence
        Vehicule v = agence.enregistrerVehicule(
                "AB-123-CD", "Renault", "Clio", Gamme.ECONOMIQUE);

        // Vérification que l'immatriculation est correctement enregistrée
        assertEquals("AB-123-CD", v.getImmatriculation());

        // Vérification que le véhicule est disponible après son enregistrement
        assertTrue(v.estDisponible());

        // Vérification que l'agence contient exactement un véhicule
        assertEquals(1, agence.nombreVehicules());

        System.out.println("SUCCES : Le vehicule a ete enregistre correctement.\n");
    }

    @Test
    @DisplayName("Refuse une immatriculation en double")
    void enregistrerVehicule_refuseImmatriculationEnDouble() throws VehiculeDejaEnregistreException {

        System.out.println("TEST 2 : Refus d'une immatriculation en double");

        // Création d'une nouvelle agence
        Agence agence = new Agence();

        // Enregistrement du premier véhicule
        agence.enregistrerVehicule(
                "AB-123-CD", "Renault", "Clio", Gamme.ECONOMIQUE);

        // Tentative d'enregistrement d'un deuxième véhicule
        // avec la même immatriculation
        assertThrows(
                VehiculeDejaEnregistreException.class,
                () -> agence.enregistrerVehicule(
                        "AB-123-CD", "Peugeot", "208", Gamme.STANDARD)
        );

        // Vérification que le deuxième véhicule n'a pas été ajouté
        assertEquals(1, agence.nombreVehicules());

        System.out.println("SUCCES : L'immatriculation en double a ete refusee.\n");
    }
}
