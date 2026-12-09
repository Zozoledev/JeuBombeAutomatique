package model.entities;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import model.board.AbstractBoardElement;
import model.board.BoardElement;
import model.stats.StatHolder;
import model.stats.StatRegistry;
import model.stats.Variable;

/** Représente un élément du modèle du jeu. */
public abstract class AbstractEntity extends AbstractBoardElement
        implements StatHolder {

    private static final String NULL_STATS_MESSAGE =
        "The map of stats must not be null";
    private static final String UNKNOWN_STAT_MESSAGE =
        "Unknown stat id: ";
    private static final String NULL_REGISTRY_MESSAGE =
        "The stat registry must not be null";
    private static final String NULL_VARS_MESSAGE =
        "The list of stats must not be null";

    private final Map<Integer, Integer> stats;

    /**
     * Construit l’élément correspondant.
     * @param stats les statistiques initiales de l'entité
     */
    protected AbstractEntity(Map<Integer, Integer> stats) {

        this(stats, null);
    }

    /**
     * Construit l’élément correspondant.
     * @param stats les statistiques initiales de l'entité
     * @param owners les acteurs autorisés à voir l'entité
     */
    protected AbstractEntity(Map<Integer, Integer> stats, Set<BoardElement> owners) {

        super(owners);
        Objects.requireNonNull(stats, NULL_STATS_MESSAGE);

        this.stats = new HashMap<>(stats);
    }

    /**
     * Construit les stats d'une entité à partir de la liste de ses stats et de leurs valeurs par défaut.
     * Statique car les stats doivent exister avant l'appel au constructeur.
     *
     * @param registry le registre qui donne la valeur par défaut de chaque stat
     * @param vars     les stats de l'entité, ex. PLAYER_STATS
     * @return les stats (id de la stat -> valeur par défaut)
     */
    protected static Map<Integer, Integer> initStats(StatRegistry registry, List<Variable> vars) {

        Objects.requireNonNull(registry, NULL_REGISTRY_MESSAGE);
        Objects.requireNonNull(vars, NULL_VARS_MESSAGE);

        Map<Integer, Integer> stats = new HashMap<>();

        for (Variable var : vars) {
            stats.put(var.ordinal(), registry.getValue(var));
        }

        return stats;
    }

    @Override
    /**
     * Retourne la valeur de la statistique demandée.
     * @param id l'identifiant de la statistique
     */
    public int getStat(int id) {

        Integer value = stats.get(id);

        if (value == null) {

            throw new IllegalArgumentException(UNKNOWN_STAT_MESSAGE + id);
        }

        return value;
    }

    @Override
    /**
     * Indique si l'entité possède la statistique indiquée.
     * @param id l'identifiant de la statistique
     */
    public boolean hasStat(int id) {
        return stats.containsKey(id);
    }

    @Override
    /**
     * Modifie la valeur d'une statistique de l'entité.
     * @param id l'identifiant de la statistique
     * @param value la nouvelle valeur
     */
    public void modifyStat(int id, int value) {

        stats.put(id, getStat(id) + value);
        fireChangement();
    }
}