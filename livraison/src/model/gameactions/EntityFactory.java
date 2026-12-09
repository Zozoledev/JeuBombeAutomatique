package model.gameactions;

import model.board.BoardElement;
import model.board.EditableGameBoard;

/**
 * Fabrique d'entités posables (mine, bombe, ...).
 */
public interface EntityFactory {

    /**
     * @param board le plateau sur lequel l'entité sera posée
     * @param owner l'élément qui pose l'entité (devient son propriétaire)
     * @return la nouvelle entité
     */
    BoardElement createBordElement(EditableGameBoard board, BoardElement owner);
}
