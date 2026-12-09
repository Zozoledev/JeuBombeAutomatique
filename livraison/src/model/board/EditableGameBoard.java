package model.board;

/** Définit le contrat utilisé par le modèle du jeu. */
public interface EditableGameBoard extends GameBoard {

    boolean addElementAt(BoardElement e, Position pos);

    boolean removeElement(BoardElement e);
}