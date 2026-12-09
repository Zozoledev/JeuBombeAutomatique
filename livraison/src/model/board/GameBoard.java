package model.board;

import model.observer.ListanableMatrix;
import util.observer.ModelListener;

/** Définit le contrat utilisé par le modèle du jeu. */
public interface GameBoard extends ListanableMatrix, ModelListener {

    BoardElement getElementAt(Position pos);

    Position getPositionOf(BoardElement element);

    int getRowSize();

    int getColumnSize();
}