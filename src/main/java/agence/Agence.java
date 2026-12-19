package agence;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class Agence {

    private final Map<String, Vehicule> vehicules = new HashMap<>();
    private final Map<String, Location> locationsEnCours = new HashMap<>();
    private int prochainIdLocation = 1;

    public Vehicule enregistrerVehicule(String immatriculation, String marque, String modele, Gamme gamme)
            throws VehiculeDejaEnregistreException {
        if (vehicules.containsKey(immatriculation)) {
            throw new VehiculeDejaEnregistreException(immatriculation);
        }
        Vehicule vehicule = new Vehicule(immatriculation, marque, modele, gamme);
        vehicules.put(immatriculation, vehicule);
        return vehicule;
    }

    public int nombreVehicules() {
        return vehicules.size();
    }

    public Location louer(Client client, String immatriculation, LocalDate dateDebut,
                          int dureeJours, Set<OptionAssurance> options)
            throws VehiculeIntrouvableException, VehiculeIndisponibleException {
        Vehicule vehicule = trouverVehicule(immatriculation);
        if (!vehicule.estDisponible()) {
            throw new VehiculeIndisponibleException(immatriculation);
        }
        Location location = new Location(prochainIdLocation, client, vehicule, dateDebut, dureeJours, options);
        prochainIdLocation++;
        vehicule.marquerLoue();
        locationsEnCours.put(immatriculation, location);
        return location;
    }

    private Vehicule trouverVehicule(String immatriculation) throws VehiculeIntrouvableException {
        Vehicule vehicule = vehicules.get(immatriculation);
        if (vehicule == null) {
            throw new VehiculeIntrouvableException(immatriculation);
        }
        return vehicule;
    }

}