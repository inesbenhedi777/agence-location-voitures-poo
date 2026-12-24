package agence;

public class VehiculeIntrouvableException extends AgenceException {

    public VehiculeIntrouvableException(String immatriculation) {
        super("Le vehicule " + immatriculation + " est introuvable");
    }
}