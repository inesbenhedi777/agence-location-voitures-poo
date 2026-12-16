package agence;

public class Vehicule {

    private final String immatriculation;
    private final String marque;
    private final String modele;
    private final Gamme gamme;
    private boolean disponible = true;

    public Vehicule(String immatriculation, String marque, String modele, Gamme gamme) {
        if (immatriculation == null || immatriculation.isBlank()) {
            throw new IllegalArgumentException("L'immatriculation est obligatoire");
        }
        if (gamme == null) {
            throw new IllegalArgumentException("La gamme est obligatoire");
        }
        this.immatriculation = immatriculation;
        this.marque = marque;
        this.modele = modele;
        this.gamme = gamme;
    }

    public String getImmatriculation() { return immatriculation; }
    public String getMarque() { return marque; }
    public String getModele() { return modele; }
    public Gamme getGamme() { return gamme; }

    public boolean estDisponible() { return disponible; }
    public void marquerLoue() { disponible = false; }
    public void marquerDisponible() { disponible = true; }
}