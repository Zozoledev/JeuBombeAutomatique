package model.gameactions;

import java.util.Objects;

import model.board.BoardElement;
import model.board.EditableGameBoard;
import model.stats.StatHolder;
import model.stats.Variable;

/**
 * Décorateur : ajoute un coût en énergie (ACTIONCOST de l'acteur) à une action.
 *
 * L'action reste faisable même si l'acteur n'a pas assez d'énergie :
 * il la fait, paie, et s'il tombe à 0 ou moins, il meurt (DieAction).
 */
public class CostlyAction implements GameAction {

    private static final String NULL_ACTION_MESSAGE = "The action must not be null";
    private static final String NULL_ACTOR_MESSAGE = "The actor must not be null";
    private static final String NULL_BOARD_MESSAGE = "The board must not be null";

    private final GameAction action;
    private final BoardElement actor;
    private final EditableGameBoard board;

    /**
     * @param action l'action à faire payer
     * @param actor  l'élément qui fait l'action et qui paie
     * @param board  le plateau (pour retirer l'acteur s'il meurt)
     */
    public CostlyAction(GameAction action, BoardElement actor, EditableGameBoard board) {
        this.action = Objects.requireNonNull(action, NULL_ACTION_MESSAGE);
        this.actor = Objects.requireNonNull(actor, NULL_ACTOR_MESSAGE);
        this.board = Objects.requireNonNull(board, NULL_BOARD_MESSAGE);
    }

    /** L'énergie n'entre pas en compte : seule la validité de l'action elle-même compte. */
    @Override
    /**
     * Indique si l'action peut être réalisée dans son état actuel.
     */
    public boolean isValid() {
        return action.isValid();
    }

    @Override
    /**
     * Exécute l'action.
     */
    public void execute() {
        if (!action.isValid()) {
            return;
        }

        action.execute();
        payCost();
    }

    private void payCost() {
        if (!(actor instanceof StatHolder)) {
            return;
        }

        StatHolder payer = (StatHolder) actor;
        int energy = Variable.ENERGY.ordinal();
        int cost = Variable.ACTIONCOST.ordinal();

        if (!payer.hasStat(energy) || !payer.hasStat(cost)) {
            return;
        }

        payer.modifyStat(energy, -payer.getStat(cost));

        if (payer.getStat(energy) <= 0) {
            new DieAction(board, actor).execute();
        }
    }
}
