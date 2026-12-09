package mocks;

import java.util.ArrayList;
import java.util.List;

import model.board.BoardElement;
import model.board.EditableGameBoard;
import model.board.Position;
import model.observer.MatrixListener;
import util.observer.ModelListener;

/**
 * Mock d'un plateau modifiable : dimensions constantes,
 * retient les éléments posés et leurs positions (dans l'ordre),
 * renvoie un occupant et un résultat d'ajout fixés par le test.
 */
public class MockEditableBoard implements EditableGameBoard {

    public static final int ROWS = 2;
    public static final int COLUMNS = 3;

    public BoardElement occupant = null;
    public boolean addResult = true;

    public final List<BoardElement> placedElements = new ArrayList<>();
    public final List<Position> placedPositions = new ArrayList<>();

    @Override
    public boolean addElementAt(BoardElement e, Position pos) {
        placedElements.add(e);
        placedPositions.add(pos);
        return addResult;
    }

    @Override
    public boolean removeElement(BoardElement e) {
        return false;
    }

    @Override
    public BoardElement getElementAt(Position pos) {
        return occupant;
    }

    @Override
    public Position getPositionOf(BoardElement element) {
        return null;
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
