package mocks;

import model.board.BoardElement;
import model.board.GameBoard;
import model.board.Position;
import model.observer.MatrixListener;
import util.observer.ModelListener;

/**
 * Mock d'un plateau : dimensions constantes, renvoie l'élément qu'on lui donne
 * (à la position du mock) et retient qui s'abonne à lui.
 */
public class MockGameBoard implements GameBoard {

    public static final int ROWS = 5;
    public static final int COLUMNS = 7;

    public BoardElement element = null;
    public Position position = new MockPosition();
    public MatrixListener matrixListener = null;

    @Override
    public BoardElement getElementAt(Position pos) {
        return element;
    }

    @Override
    public Position getPositionOf(BoardElement e) {
        return e == element ? position : null;
    }

    @Override
    public int getRowSize() {
        return ROWS;
    }

    @Override
    public int getColumnSize() {
        return COLUMNS;
    }

    @Override
    public void addListener(MatrixListener ml) {
        matrixListener = ml;
    }

    @Override
    public void addListener(ModelListener l) {
    }

    @Override
    public void removeListener(ModelListener l) {
    }

    @Override
    public void modelUpdate(Object source) {
    }
}
