package agence;

public class VehiculeNonLoueException extends AgenceException {

    public VehiculeNonLoueException(String immatriculation) {
        super("Le vehicule " + immatriculation + " n'est pas en cours de location");
    }
}