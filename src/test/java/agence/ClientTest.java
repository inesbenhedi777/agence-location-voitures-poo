
package agence;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Tests de la classe Client")
class ClientTest {

    @Test
    @DisplayName("Crée un client valide")
    void creeUnClientValide() {
        System.out.println("TEST 1 : Création d'un client valide");

        // Création d'un client avec un identifiant et un nom valides
        Client c = new Client(1, "Ben Ali");

        // Vérification que l'identifiant est correctement enregistré
        assertEquals(1, c.getIdClient(),
                "L'identifiant doit etre conserve");

        // Vérification que le nom est correctement enregistré
        assertEquals("Ben Ali", c.getNom(),
                "Le nom doit etre conserve");

        System.out.println("SUCCES : Le client a ete cree correctement.\n");
    }

    @Test
    @DisplayName("Refuse un nom vide")
    void refuseNomVide() {
        System.out.println("TEST 2 : Refus d'un nom vide");

        // Vérification qu'une exception est levée si le nom est vide
        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> new Client(1, " "),
                "Un nom vide doit etre refuse"
        );

        // Vérification du message d'erreur retourné
        assertEquals("Le nom du client est obligatoire", e.getMessage());

        System.out.println("SUCCES : Le nom vide a ete refuse.\n");
    }

    @Test
    @DisplayName("Refuse un nom absent (null)")
    void refuseNomNull() {
        System.out.println("TEST 3 : Refus d'un nom null");

        // Vérification qu'une exception est levée si le nom est null
        assertThrows(
                IllegalArgumentException.class,
                () -> new Client(1, null),
                "Un nom null doit etre refuse"
        );

        System.out.println("SUCCES : Le nom null a ete refuse.\n");
    }
}
