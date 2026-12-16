package agence;

public class Vehicule {

    private final String immatriculation;
    private final String marque;
    private final String modele;
    private final Gamme gamme;
    private boolean disponible = true;

    public Vehicule(String immatriculation, String marque, String modele, Gamme gamme) {
        this.immatriculation = exiger(immatriculation, "L'immatriculation");
        this.marque = exiger(marque, "La marque");
        this.modele = exiger(modele, "Le modele");
        if (gamme == null) {
            throw new IllegalArgumentException("La gamme est obligatoire");
        }
        this.gamme = gamme;
    }

    private static String exiger(String valeur, String champ) {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException(champ + " est obligatoire");
        }
        return valeur;
    }

    public String getImmatriculation() { return immatriculation; }
    public String getMarque() { return marque; }
    public String getModele() { return modele; }
    public Gamme getGamme() { return gamme; }

    public boolean estDisponible() { return disponible; }
    public void marquerLoue() { disponible = false; }
    public void marquerDisponible() { disponible = true; }
}