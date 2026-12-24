package agence;

public class VehiculeDejaEnregistreException extends AgenceException {

    public VehiculeDejaEnregistreException(String immatriculation) {
        super("Le vehicule " + immatriculation + " est deja enregistre");
    }
}