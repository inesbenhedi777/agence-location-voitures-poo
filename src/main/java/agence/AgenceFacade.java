package agence;

import java.time.LocalDate;
import java.util.Set;

public class AgenceFacade {

    private final Agence agence;
    private final Facturation facturation;

    public AgenceFacade(Agence agence, Facturation facturation) {
        if (agence == null || facturation == null) {
            throw new IllegalArgumentException("L'agence et la facturation sont obligatoires");
        }
        this.agence = agence;
        this.facturation = facturation;
    }

    public Vehicule enregistrerVehicule(String immatriculation, String marque, String modele, Gamme gamme)
            throws VehiculeDejaEnregistreException {
        return agence.enregistrerVehicule(immatriculation, marque, modele, gamme);
    }

    public Location louer(Client client, String immatriculation, LocalDate dateDebut,
                          int dureeJours, Set<OptionAssurance> options)
            throws VehiculeIntrouvableException, VehiculeIndisponibleException {
        return agence.louer(client, immatriculation, dateDebut, dureeJours, options);
    }

    public Facture restituer(String immatriculation)
            throws VehiculeIntrouvableException, VehiculeNonLoueException {
        Location location = agence.restituer(immatriculation);
        double montant = facturation.calculerMontant(location);
        return new Facture(location, montant);
    }
}