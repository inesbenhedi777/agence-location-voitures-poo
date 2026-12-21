package agence;

import java.util.EnumMap;
import java.util.Map;

public class Main {

    public static void main(String[] args) throws Exception {
        // Assemblage : c'est ici (et nulle part ailleurs) qu'on associe chaque gamme a son tarif
        Map<Gamme, PolitiqueTarif> tarifs = new EnumMap<>(Gamme.class);
        tarifs.put(Gamme.ECONOMIQUE, new TarifEconomique());
        tarifs.put(Gamme.STANDARD, new TarifStandard());
        tarifs.put(Gamme.LUXE, new TarifLuxe());

        Facturation facturation = new Facturation(tarifs);
        Agence agence = new Agence();

        // Petite demonstration
        agence.enregistrerVehicule("AB-123-CD", "Renault", "Clio", Gamme.ECONOMIQUE);
        agence.enregistrerVehicule("EF-456-GH", "Peugeot", "508", Gamme.STANDARD);

        Client client = new Client(1, "Ali");
        agence.louer(client, "AB-123-CD", 3, true, true, false);
        Location location = agence.restituer("AB-123-CD");

        System.out.println("Location de " + location.getClient().getNom()
                + " : " + location.getVehicule().getMarque() + " " + location.getVehicule().getModele()
                + " pendant " + location.getNbJours() + " jours");
        System.out.println("Montant : " + facturation.calculerMontant(location) + " DT");
    }
}