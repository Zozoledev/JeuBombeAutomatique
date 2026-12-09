package model.actionfactories;

import model.board.BoardElement;
import model.board.EditableGameBoard;
import model.gameactions.GameAction;

/**
 * Fabrique d'actions : crée une GameAction pour un acteur sur un plateau donné, dans une direction.
 */
public interface ActionFactory {

    /**
     * @param board     le plateau sur lequel agit l'action
     * @param actor     l'élément qui fait l'action
     * @param direction la direction de l'action (Direction.NONE si l'action n'en a pas)
     * @return l'action créée
     */
    GameAction create(EditableGameBoard board, BoardElement actor, Direction direction);
}
