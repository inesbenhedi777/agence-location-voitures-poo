package agence;

@FunctionalInterface
public interface PolitiqueTarif {

    /** Prix de la location (sans assurance) pour un nombre de jours donne. */
    double calculer(int nbJours);
}