package agence;

public class VehiculeIndisponibleException extends AgenceException {

    public VehiculeIndisponibleException(String immatriculation) {
        super("Le vehicule " + immatriculation + " est deja loue");
    }
}