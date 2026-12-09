package model.stats;




/** Représente un élément du modèle du jeu. */
public class StatDefinition {
    private final int id;
    private final int defaultValue;


    /**
     * Construit l’élément correspondant.
     * @param id l'identifiant de la statistique
     * @param defaultValue la valeur par défaut
     */
    public StatDefinition(int id, int defaultValue) {
        this.id = id;
        this.defaultValue = defaultValue;
    }
    /**
     * Copie du constructeur.
     *
     * @param other l'objet à copier
     */
    public StatDefinition(StatDefinition other) {
        this(other.id, other.defaultValue);
    }

    /**
     * Retourne l'identifiant de la statistique.
     */
    public int getId() {
        return id;
    }

    /**
     * Retourne la valeur courante de la statistique.
     */
    public int getValue() {
        return defaultValue;
    }
}
