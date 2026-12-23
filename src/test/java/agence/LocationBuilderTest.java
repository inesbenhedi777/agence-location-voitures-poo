package agence;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Location.Builder")
class LocationBuilderTest {

    private Client client;
    private Vehicule vehicule;
    private LocalDate debut;

    @BeforeEach
    void preparer() {


        client = new Client(1, "Ben Ali");
        vehicule = new Vehicule("AB-123-CD", "Renault", "Clio", Gamme.ECONOMIQUE);
        debut = LocalDate.of(2026, 12, 20);

        System.out.println("Client créé : Ben Ali");
        System.out.println("Véhicule créé : Renault Clio");
        System.out.println("Date de début : " + debut);
        System.out.println("Préparation terminée !");
    }

    @Test
    @DisplayName("construit une location complete")
    void construitUneLocationComplete() {

        System.out.println("\n[TEST 1] CONSTRUCTION D'UNE LOCATION COMPLETE");

        System.out.println("Utilisation du Builder pour construire une location...");

        Location l = Location.builder()
                .idLocation(7)
                .client(client)
                .vehicule(vehicule)
                .dateDebut(debut)
                .dureeJours(3)
                .options(Set.of(OptionAssurance.VOL))
                .build();

        System.out.println("Location construite avec succès !");
        System.out.println("Identifiant : " + l.getIdLocation());
        System.out.println("Client : " + l.getClient());
        System.out.println("Véhicule : " + l.getVehicule());
        System.out.println("Date de début : " + l.getDateDebut());
        System.out.println("Durée : " + l.getDureeJours() + " jours");
        System.out.println("Options : " + l.getOptions());

        assertEquals(7, l.getIdLocation());

        assertSame(client, l.getClient());

        assertSame(vehicule, l.getVehicule());


        assertEquals(debut, l.getDateDebut());


        assertEquals(3, l.getDureeJours());

        assertTrue(l.getOptions().contains(OptionAssurance.VOL));

        System.out.println("Toutes les propriétés ont été vérifiées.");
        System.out.println("RESULTAT : Construction complète réussie !");
    }


    @Test
    @DisplayName("sans options, aucune assurance par defaut")
    void aucuneAssuranceParDefaut() {

        System.out.println("\n[TEST 2] OPTIONS PAR DEFAUT");

        System.out.println("Construction d'une location sans préciser les assurances...");

        Location l = Location.builder()
                .idLocation(1)
                .client(client)
                .vehicule(vehicule)
                .dateDebut(debut)
                .dureeJours(3)
                .build();

        System.out.println("Location construite sans options.");
        System.out.println("Options obtenues : " + l.getOptions());


        assertTrue(l.getOptions().isEmpty(),
                "Une location sans options n'a aucune assurance");

        System.out.println("Aucune assurance n'a été ajoutée automatiquement.");
        System.out.println("RESULTAT : Valeur par défaut correcte !");
    }


    @Test
    @DisplayName("build() refuse une location incomplete")
    void refuseUneLocationIncomplete() {

        System.out.println("\n[TEST 3] VALIDATION DES CHAMPS OBLIGATOIRES");


        System.out.println("\nTentative de construction sans client...");

        assertThrows(IllegalArgumentException.class,
                () -> Location.builder()
                        .vehicule(vehicule)
                        .dateDebut(debut)
                        .dureeJours(3)
                        .build(),
                "Le client est obligatoire");

        System.out.println("OK : La construction sans client est refusée.");


        System.out.println("\nTentative de construction sans véhicule...");

        assertThrows(IllegalArgumentException.class,
                () -> Location.builder()
                        .client(client)
                        .dateDebut(debut)
                        .dureeJours(3)
                        .build(),
                "Le vehicule est obligatoire");

        System.out.println("OK : La construction sans véhicule est refusée.");


        System.out.println("\nTentative de construction sans date de début...");

        assertThrows(IllegalArgumentException.class,
                () -> Location.builder()
                        .client(client)
                        .vehicule(vehicule)
                        .dureeJours(3)
                        .build(),
                "La date de debut est obligatoire");

        System.out.println("OK : La construction sans date est refusée.");

        System.out.println("RESULTAT : Tous les champs obligatoires sont vérifiés !");
    }


    @Test
    @DisplayName("build() refuse une duree non renseignee")
    void refuseUneDureeNonRenseignee() {

        System.out.println("\n[TEST 4] VALIDATION DE LA DUREE");

        System.out.println("Tentative de construction sans préciser la durée...");

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> Location.builder()
                        .client(client)
                        .vehicule(vehicule)
                        .dateDebut(debut)
                        .build());

        System.out.println("Erreur détectée : " + e.getMessage());


        assertEquals("La duree doit etre d'au moins 1 jour", e.getMessage());

        System.out.println("La durée obligatoire est correctement vérifiée.");
        System.out.println("RESULTAT : Construction refusée comme prévu !");
    }

    @Test
    @DisplayName("les options sont copiees : les modifier apres coup est sans effet")
    void lesOptionsSontCopiees() {

        System.out.println("\n[TEST 5] COPIE DES OPTIONS");


        Set<OptionAssurance> options = new HashSet<>();

        System.out.println("Création d'un Set d'assurances vide.");


        Location l = Location.builder()
                .client(client)
                .vehicule(vehicule)
                .dateDebut(debut)
                .dureeJours(3)
                .options(options)
                .build();

        System.out.println("Location construite avec les options : " + options);

        System.out.println("Ajout de l'assurance VOL dans le Set original...");

        options.add(OptionAssurance.VOL);

        System.out.println("Options du Set original : " + options);
        System.out.println("Options de la location : " + l.getOptions());


        assertTrue(l.getOptions().isEmpty(),
                "La location ne doit pas suivre les modifications du Set d'origine");

        System.out.println("La location conserve ses propres options.");
        System.out.println("RESULTAT : La copie indépendante des options fonctionne !");
    }
}
