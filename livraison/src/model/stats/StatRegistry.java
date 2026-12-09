package model.stats;

import java.util.HashMap;
import java.util.Map;

/** Représente un élément du modèle du jeu. */
public class StatRegistry {

    /** Registre principal, initialisé avec les valeurs par défaut. */
    public static final StatRegistry MAIN_REGISTRY = createMainRegistry();

    private static StatRegistry createMainRegistry() {
        StatRegistry registry = new StatRegistry(new HashMap<>());
        registry.initDefaultStats();
        return registry;
    }

    private Map<Integer, StatDefinition> registre;


    /**
     * Construit l’élément correspondant.
     * @param registre la table associée au registre
     */
    public StatRegistry(Map<Integer, StatDefinition> registre) {
        this.registre = new HashMap<>(registre);
    }


    /**
     * Enregistre une statistique avec sa variable et sa valeur par défaut dans le registre
     *
     * @param var          la variable de la statistique
     * @param defaultValue la valeur par défaut de la statistique
     */
    public void register(Variable var, int defaultValue){
        registre.put(var.ordinal(), new StatDefinition(var.ordinal(),defaultValue));
    }
    /**
     * Initialise les statistiques avec leurs valeurs par défaut.
     */
    public void initDefaultStats() {
        register(Variable.ENERGY, 100);
        register(Variable.DAMAGE, 10);
        register(Variable.AMOUNTOFBOMBS, 3);
        register(Variable.AMOUNTOFARROW, 5);
        register(Variable.AMOUNTOFMINES, 2);
        register(Variable.ACTIONCOST, 1);
        register(Variable.TURNSBEFOREEXPLOSION, 3);
        register(Variable.HEALAMOUNT, 10);
        register(Variable.SHOOTRANGE, 5);
        register(Variable.AMOUNTOFSHIELDS, 2);
        register(Variable.SHIELDED, 0);
    }
    /**
     * Récupère la définition d'une statistique à partir de sa variable.
     *
     * @param var la variable de la statistique
     * @return la valeur de la statistique correspondante, ou null si elle n'est pas enregistrée
     */
    public StatDefinition get(Variable var) {

        return registre.get(var.ordinal());
    }
    /**
     * Retourne la valeur courante de la statistique.
     * @param var la variable de statistique
     */
    public int getValue(Variable var) {

        return registre.get(var.ordinal()).getValue();
    }
}
