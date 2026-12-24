package agence;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("AgenceFacade")
class AgenceFacadeTest {

    private static final double PRECISION = 0.001;
    private AgenceFacade facade;
    private Client client;

    @BeforeEach
    void preparer() {
        System.out.println("\n[INITIALISATION] Preparation de l'agence...");

        Map<Gamme, PolitiqueTarif> tarifs = new EnumMap<>(Gamme.class);
        tarifs.put(Gamme.ECONOMIQUE, new TarifEconomique());
        tarifs.put(Gamme.STANDARD, new TarifStandard());
        tarifs.put(Gamme.LUXE, new TarifLuxe());

        facade = new AgenceFacade(new Agence(), new Facturation(tarifs));
        client = new Client(1, "Ali");

        System.out.println("OK : AgenceFacade et client Ali sont prets.");
    }

    @Test
    @DisplayName("enregistrer, louer puis restituer : la facture est calculee")
    void parcoursComplet() throws Exception {

        System.out.println("\n[TEST 1] PARCOURS COMPLET");

        System.out.println("1. Enregistrement du vehicule Renault Clio...");
        facade.enregistrerVehicule("AB-123-CD", "Renault", "Clio", Gamme.ECONOMIQUE);

        System.out.println("2. Location du vehicule par Ali...");
        Location louee = facade.louer(client, "AB-123-CD", LocalDate.of(2026, 12, 20), 3,
                Set.of(OptionAssurance.VOL, OptionAssurance.BRIS_DE_GLACE));

        System.out.println("3. Restitution du vehicule et generation de la facture...");
        Facture facture = facade.restituer("AB-123-CD");

        System.out.println("4. Verification du lien entre la facture et la location...");
        assertSame(louee, facture.getLocation(), "La facture est liee a la location restituee");

        System.out.println("5. Verification du montant total : 156 DT...");
        assertEquals(156.0, facture.getMontantTotal(), PRECISION, "120 + (8 + 4) x 3");

        System.out.println("RESULTAT : Le parcours complet fonctionne correctement !");
    }

    @Test
    @DisplayName("un vehicule restitue peut etre reloue")
    void vehiculeRestitueRedevientLouable() throws Exception {

        System.out.println("\n[TEST 2] UN VEHICULE RESTITUE PEUT ETRE RELOUE");

        System.out.println("1. Enregistrement du vehicule...");
        facade.enregistrerVehicule("AB-123-CD", "Renault", "Clio", Gamme.ECONOMIQUE);

        System.out.println("2. Premiere location...");
        facade.louer(client, "AB-123-CD", LocalDate.of(2026, 12, 20), 3, Set.of());

        System.out.println("3. Restitution du vehicule...");
        facade.restituer("AB-123-CD");

        System.out.println("4. Tentative d'une nouvelle location...");
        assertDoesNotThrow(() -> facade.louer(client, "AB-123-CD", LocalDate.of(2026, 12, 25), 2, Set.of()));

        System.out.println("RESULTAT : Le vehicule restitue peut etre reloue !");
    }

    @Test
    @DisplayName("restituer un vehicule non loue est refuse")
    void restituerNonLoue() throws Exception {

        System.out.println("\n[TEST 3] REFUS DE RESTITUTION D'UN VEHICULE NON LOUE");

        System.out.println("1. Enregistrement du vehicule...");
        facade.enregistrerVehicule("AB-123-CD", "Renault", "Clio", Gamme.ECONOMIQUE);

        System.out.println("2. Tentative de restitution sans location...");
        assertThrows(VehiculeNonLoueException.class, () -> facade.restituer("AB-123-CD"));

        System.out.println("RESULTAT : La restitution est correctement refusee !");
    }

    @Test
    @DisplayName("refuse une agence ou une facturation absente")
    void refuseDependancesAbsentes() {

        System.out.println("\n[TEST 4] VERIFICATION DES DEPENDANCES ABSENTES");

        System.out.println("1. Tentative de creation avec une agence absente...");
        assertThrows(IllegalArgumentException.class, () -> new AgenceFacade(null, new Facturation(Map.of())));

        System.out.println("2. Tentative de creation avec une facturation absente...");
        assertThrows(IllegalArgumentException.class, () -> new AgenceFacade(new Agence(), null));

        System.out.println("RESULTAT : Les dependances absentes sont correctement refusees !");
    }
}
