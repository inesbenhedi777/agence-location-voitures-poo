package agence;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

public class Location {

    private final int idLocation;
    private final Client client;
    private final Vehicule vehicule;
    private final LocalDate dateDebut;
    private final int dureeJours;
    private final Set<OptionAssurance> options;

    public Location(int idLocation, Client client, Vehicule vehicule, LocalDate dateDebut,
                    int dureeJours, Set<OptionAssurance> options) {
        if (client == null || vehicule == null || dateDebut == null || options == null) {
            throw new IllegalArgumentException("Client, vehicule, date de debut et options sont obligatoires");
        }
        if (dureeJours <= 0) {
            throw new IllegalArgumentException("La duree doit etre d'au moins 1 jour");
        }
        this.idLocation = idLocation;
        this.client = client;
        this.vehicule = vehicule;
        this.dateDebut = dateDebut;
        this.dureeJours = dureeJours;
        this.options = new HashSet<>(options);
    }

    public int getIdLocation() { return idLocation; }
    public Client getClient() { return client; }
    public Vehicule getVehicule() { return vehicule; }
    public LocalDate getDateDebut() { return dateDebut; }
    public int getDureeJours() { return dureeJours; }
    public Set<OptionAssurance> getOptions() { return new HashSet<>(options); }
}