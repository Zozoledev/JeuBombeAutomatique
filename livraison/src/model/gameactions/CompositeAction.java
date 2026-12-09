package model.gameactions;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Représente un élément du modèle du jeu. */
public class CompositeAction implements GameAction {

    private static final String NULL_ACTIONS_MESSAGE =
        "The list of actions must not be null";
    private static final String NULL_ACTION_MESSAGE =
        "The list of actions must not contain null";

    private final List<GameAction> actions;

    /**
     * Construit l’élément correspondant.
     * @param actions les actions composées dans l'ordre
     */
    public CompositeAction(List<GameAction> actions) {

        Objects.requireNonNull(actions, NULL_ACTIONS_MESSAGE);

        this.actions = new ArrayList<>(actions);

        for (GameAction action : this.actions) {

            Objects.requireNonNull(action, NULL_ACTION_MESSAGE);
        }
    }

    @Override
    /**
     * Indique si l'action peut être réalisée dans son état actuel.
     */
    public boolean isValid() {

        for (GameAction action : actions) {

            if (action.isValid()) {

                return true;
            }
        }

        return false;
    }

    @Override
    /**
     * Exécute l'action.
     */
    public void execute() {

        for (GameAction action : actions) {

            if (action.isValid()) {

                action.execute();
            }
        }
    }
}