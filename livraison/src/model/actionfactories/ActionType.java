package model.actionfactories;

/**
 * Type d'action, SANS direction : la direction est donnée à part (voir Direction et ActionKey).
 * Ajouter une munition = ajouter une seule constante ici.
 */
public enum ActionType {

    MOVE,
    SHOOT,
    PLACE_MINE,
    PLACE_BOMB,
    PLACE_VISIBLE_MINE,
    PLACE_VISIBLE_BOMB,
    WAIT,
    EXPLODE,
    DAMAGE,
    SHIELD
}
