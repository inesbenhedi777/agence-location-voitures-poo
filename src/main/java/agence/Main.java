package agence;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

public class Main {

    public static void main(String[] args) throws Exception {
    
        Map<Gamme, PolitiqueTarif> tarifs = new EnumMap<>(Gamme.class);
        tarifs.put(Gamme.ECONOMIQUE, new TarifEconomique());
        tarifs.put(Gamme.STANDARD, new TarifStandard());
        tarifs.put(Gamme.LUXE, new TarifLuxe());

        Facturation facturation = new Facturation(tarifs);
        Agence agence = new Agence();

       
        agence.enregistrerVehicule("AB-123-CD", "Renault", "Clio", Gamme.ECONOMIQUE);
        agence.enregistrerVehicule("EF-456-GH", "Peugeot", "508", Gamme.STANDARD);

        Client client = new Client(1, "Ali");


        agence.louer(client, "AB-123-CD", LocalDate.of(2026, 12, 20), 3,
                Set.of(OptionAssurance.VOL, OptionAssurance.BRIS_DE_GLACE));
        afficher(facturation, agence.restituer("AB-123-CD"));

        agence.louer(client, "EF-456-GH", LocalDate.of(2026, 12, 20), 7,
                Set.of(OptionAssurance.TOUS_RISQUES));
        afficher(facturation, agence.restituer("EF-456-GH"));
    }

    private static void afficher(Facturation facturation, Location location) {
        System.out.println("Location de " + location.getClient().getNom()
                + " : " + location.getVehicule().getMarque() + " " + location.getVehicule().getModele()
                + " pendant " + location.getDureeJours() + " jours");
        System.out.println("Montant : " + facturation.calculerMontant(location) + " DT");
    }
}