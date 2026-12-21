package agence;

public interface Facturable {

    /** Montant total a payer (location + assurances deja ajoutees). */
    double montant();

    /** Duree de la location, en jours (utile aux assurances facturees au jour). */
    int nbJours();
}