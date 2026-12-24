package agence;

public class Facture {

    private final Location location;
    private final double montantTotal;

    public Facture(Location location, double montantTotal) {
        if (location == null) {
            throw new IllegalArgumentException("La location est obligatoire");
        }
        this.location = location;
        this.montantTotal = montantTotal;
    }

    public Location getLocation() { return location; }
    public double getMontantTotal() { return montantTotal; }
}