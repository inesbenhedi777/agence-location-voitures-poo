package agence;

public class VehiculeDejaEnregistreException extends Exception {

    public VehiculeDejaEnregistreException(String immatriculation) {
        super("Le vehicule " + immatriculation + " est deja enregistre");
    }
}