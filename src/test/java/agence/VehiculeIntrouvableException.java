package agence;

public class VehiculeIntrouvableException extends Exception {

    public VehiculeIntrouvableException(String immatriculation) {
        super("Le vehicule " + immatriculation + " est introuvable");
    }
}