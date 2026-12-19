package agence;

public class VehiculeIndisponibleException extends Exception {

    public VehiculeIndisponibleException(String immatriculation) {
        super("Le vehicule " + immatriculation + " est deja loue");
    }
}