package agence;

import java.util.HashMap;
import java.util.Map;

public class Agence {

    private final Map<String, Vehicule> vehicules = new HashMap<>();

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
}