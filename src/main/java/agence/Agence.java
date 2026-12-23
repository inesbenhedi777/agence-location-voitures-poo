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
        Location location = Location.builder()
                .idLocation(prochainIdLocation)
                .client(client)
                .vehicule(vehicule)
                .dateDebut(dateDebut)
                .dureeJours(dureeJours)
                .options(options)
                .build();
        prochainIdLocation++;
        vehicule.marquerLoue();
        locationsEnCours.put(immatriculation, location);
        return location;
    }

    public Location restituer(String immatriculation)
            throws VehiculeIntrouvableException, VehiculeNonLoueException {
        Vehicule vehicule = trouverVehicule(immatriculation);
        Location location = locationsEnCours.remove(immatriculation);
        if (location == null) {
            throw new VehiculeNonLoueException(immatriculation);
        }
        vehicule.marquerDisponible();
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