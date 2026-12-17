package agence;

public class Client {

    private final int idClient;
    private final String nom;

    public Client(int idClient, String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du client est obligatoire");
        }
        this.idClient = idClient;
        this.nom = nom;
    }

    public int getIdClient() { return idClient; }
    public String getNom() { return nom; }
}