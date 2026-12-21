package agence;

public class VehiculeIndisponibleException extends Exception {

    public VehiculeIndisponibleException(String immatriculation) {
        super("Le vehicule " + immatriculation + " n'est pas disponible");
    }
}