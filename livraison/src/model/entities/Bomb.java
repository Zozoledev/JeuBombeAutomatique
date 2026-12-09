package model.entities;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import model.board.BoardElement;
import model.board.EditableGameBoard;
import model.engine.ActionMaker;
import model.actionfactories.ActionRegistry;
import model.actionfactories.ActionKey;
import model.actionfactories.ActionType;
import model.gameactions.GameAction;
import model.stats.StatRegistry;
import model.stats.Variable;

/** Représente un élément du modèle du jeu. */
public class Bomb extends AbstractEntity implements ActionMaker {

    private static final String NULL_BOARD_MESSAGE =
        "The master board must not be null";
    private static final String NULL_TYPE_MESSAGE =
        "The action type must not be null";
    private static final String NULL_ACTION_MESSAGE =
        "The action must not be null";

    // stats d'une bombe, initialisées avec leur valeur par défaut du registre
    private static final List<Variable> BOMB_STATS = List.of(
            Variable.TURNSBEFOREEXPLOSION,
            Variable.DAMAGE
    );

    private final Map<ActionKey, GameAction> possibleActions = new HashMap<>();

    private Bomb(Map<Integer, Integer> stats, Set<BoardElement> owners) {

        super(stats, owners);
    }

    /**
     * Crée l'objet demandé par cette partie du modèle.
     * @param registry le registre des statistiques
     * @param masterBoard le plateau principal
     * @param owners les acteurs autorisés à voir l'entité
     */
    public static Bomb createBomb(StatRegistry registry, EditableGameBoard masterBoard,
            Set<BoardElement> owners) {

        Objects.requireNonNull(masterBoard, NULL_BOARD_MESSAGE);

        Bomb bomb = new Bomb(initStats(registry, BOMB_STATS), owners);

        // the actions need the bomb, so they are added after it is created
        bomb.addAvailableAction(ActionKey.of(ActionType.EXPLODE),
                ActionRegistry.MAIN_REGISTRY.create(ActionType.EXPLODE, masterBoard, bomb));

        return bomb;
    }

    /**
     * Retourne le nombre de tours restant avant l'effet de la bombe.
     */
    public int getRemainingTurns() {
        return getStat(Variable.TURNSBEFOREEXPLOSION.ordinal());
    }

    /**
     * Ajoute une action disponible sous la clé indiquée.
     * @param id l'identifiant de la statistique
     * @param action l'action à exécuter
     */
    public void addAvailableAction(ActionKey id, GameAction action) {

        Objects.requireNonNull(id, NULL_TYPE_MESSAGE);
        Objects.requireNonNull(action, NULL_ACTION_MESSAGE);

        possibleActions.put(id, action);
    }

    @Override
    /**
     * Retourne les actions disponibles pour cet acteur.
     */
    public Map<ActionKey, GameAction> getAvailableActions() {
        return Collections.unmodifiableMap(possibleActions);
    }

    @Override
    /**
     * Choisit et effectue la prochaine action de l'acteur.
     */
    public void makeAction() {

        if (getRemainingTurns() > 0) {

            modifyStat(Variable.TURNSBEFOREEXPLOSION.ordinal(), -1);
        }

        if (getRemainingTurns() == 0) {

            GameAction explosion = possibleActions.get(ActionKey.of(ActionType.EXPLODE));

            if (explosion != null && explosion.isValid()) {

                explosion.execute();
            }
        }
    }

    @Override
    /**
     * Indique si une entité peut traverser cette case.
     */
    public boolean isPassable() {
        return false;
    }
}