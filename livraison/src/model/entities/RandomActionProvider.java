package model.entities;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

import model.board.GameBoard;
import model.engine.ActionMaker;
import model.gameactions.GameAction;

/** Représente un élément du modèle du jeu. */
public class RandomActionProvider implements ActionProvider {

    private static final String NULL_ACTOR_MESSAGE =
            "The actor must not be null";
    private static final String NULL_BOARD_MESSAGE =
            "The board must not be null";
    private static final String NULL_RANDOM_MESSAGE =
            "The random generator must not be null";

    private final Random random;

    /**
     * @param random le générateur utilisé pour choisir l'action
     *               (donner un Random avec une graine fixe permet de rejouer la même partie)
     */
    public RandomActionProvider(Random random) {
        this.random = Objects.requireNonNull(random, NULL_RANDOM_MESSAGE);
    }

    @Override
    /**
     * Choisit la prochaine action selon la stratégie du fournisseur.
     * @param actor l'acteur concerné
     * @param board le plateau sur lequel l'action est réalisée
     */
    public GameAction getNextAction(ActionMaker actor, GameBoard board) {
        Objects.requireNonNull(actor, NULL_ACTOR_MESSAGE);
        Objects.requireNonNull(board, NULL_BOARD_MESSAGE);

        List<GameAction> validActions = new ArrayList<>();

        for (GameAction action : actor.getAvailableActions().values()) {
            if (action != null && action.isValid()) {
                validActions.add(action);
            }
        }

        if (validActions.isEmpty()) {
            return null;
        }

        return validActions.get(random.nextInt(validActions.size()));
    }
}