package model.gameactions;

import java.util.Objects;

import model.stats.StatHolder;
import model.stats.Variable;

/**
 * Décorateur : l'action consomme une unité d'un stock de l'acteur (mines, bombes, flèches...).
 *
 * L'action n'est valide que s'il reste au moins une unité dans le stock.
 */
public class StockAction implements GameAction {

    private static final String NULL_ACTION_MESSAGE = "The action must not be null";
    private static final String NULL_ACTOR_MESSAGE = "The actor must not be null";
    private static final String NULL_STOCK_MESSAGE = "The stock must not be null";

    private final GameAction action;
    private final StatHolder actor;
    private final Variable stock;

    /**
     * @param action l'action qui consomme le stock
     * @param actor  l'élément qui possède le stock
     * @param stock  la stat du stock, ex. Variable.AMOUNTOFMINES
     */
    public StockAction(GameAction action, StatHolder actor, Variable stock) {
        this.action = Objects.requireNonNull(action, NULL_ACTION_MESSAGE);
        this.actor = Objects.requireNonNull(actor, NULL_ACTOR_MESSAGE);
        this.stock = Objects.requireNonNull(stock, NULL_STOCK_MESSAGE);
    }

    @Override
    /**
     * Indique si l'action peut être réalisée dans son état actuel.
     */
    public boolean isValid() {
        return actor.hasStat(stock.ordinal())
                && actor.getStat(stock.ordinal()) > 0
                && action.isValid();
    }

    @Override
    /**
     * Exécute l'action.
     */
    public void execute() {
        if (!isValid()) {
            return;
        }

        action.execute();
        actor.modifyStat(stock.ordinal(), -1);
    }
}
