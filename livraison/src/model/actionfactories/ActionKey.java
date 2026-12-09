package model.actionfactories;

import java.util.Objects;

/**
 * Identifie une action précise d'un acteur : son type ET sa direction.
 * Ex. (PLACE_MINE, UP_LEFT), (MOVE, DOWN), (WAIT, NONE).
 * @param type type de l'action
 * @param direction direction associée à l'action
 */
public record ActionKey(ActionType type, Direction direction) {

    public ActionKey {
        Objects.requireNonNull(type, "The action type must not be null");
        Objects.requireNonNull(direction, "The direction must not be null");
    }

    /** Clé d'une action sans direction. */
    public static ActionKey of(ActionType type) {
        return new ActionKey(type, Direction.NONE);
    }
}
