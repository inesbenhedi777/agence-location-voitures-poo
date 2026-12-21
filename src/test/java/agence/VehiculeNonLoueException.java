package agence;

public class VehiculeNonLoueException extends Exception {

    public VehiculeNonLoueException(String immatriculation) {
        super("Le vehicule " + immatriculation + " n'est pas en cours de location");
    }
}