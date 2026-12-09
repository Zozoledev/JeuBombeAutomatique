package model.board;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import model.observer.AbstractListanableMatrix;

/** Représente un élément du modèle du jeu. */
public class DoubleMapBoard extends AbstractListanableMatrix
        implements EditableGameBoard {

    private static final String INVALID_DIMENSIONS_MESSAGE =
        "Invalid board dimensions: ";
    private static final String POSITION_OUT_OF_BOARD_MESSAGE =
        "Position out of board: ";
    private static final String NULL_ELEMENT_MESSAGE =
        "The element must not be null";
    private static final String NULL_POSITION_MESSAGE =
        "The position must not be null";

    private final int rowSize;
    private final int columnSize;
    private final Map<BoardElement, Position> elementToPos = new HashMap<>();
    private final Map<Position, BoardElement> posToElement = new HashMap<>();

    /**
     * Construit l’élément correspondant.
     * @param rowSize le nombre de lignes du plateau
     * @param columnSize le nombre de colonnes du plateau
     */
    public DoubleMapBoard(int rowSize, int columnSize) {

        if (rowSize <= 0 || columnSize <= 0) {

            throw new IllegalArgumentException(
                    INVALID_DIMENSIONS_MESSAGE + rowSize + " x " + columnSize);
        }

        this.rowSize = rowSize;
        this.columnSize = columnSize;
    }

    @Override
    /**
     * Retourne le nombre de lignes du plateau.
     */
    public int getRowSize() {
        return rowSize;
    }

    @Override
    /**
     * Retourne le nombre de colonnes du plateau.
     */
    public int getColumnSize() {
        return columnSize;
    }

    @Override
    /**
     * Retourne l'entité présente à la position indiquée.
     * @param pos la position concernée
     */
    public BoardElement getElementAt(Position pos) {


        checkPosition(pos);
        return posToElement.get(pos);
    }

    @Override
    /**
     * Retourne la position de l'entité sur le plateau.
     * @param element l'élément à ajouter ou retirer
     */
    public Position getPositionOf(BoardElement element) {


        Position pos = elementToPos.get(element);
        return pos == null ? null : new Position(pos);
    }

    @Override
    /**
     * Place un élément à la position indiquée.
     * @param e l'élément concerné
     * @param pos la position concernée
     */
    public boolean addElementAt(BoardElement e, Position pos) {

        Objects.requireNonNull(e, NULL_ELEMENT_MESSAGE);
        checkPosition(pos);

        if (elementToPos.containsKey(e)) {

            return false;
        }

        BoardElement replaced = posToElement.remove(pos);

        if (replaced != null) {

            elementToPos.remove(replaced);
            replaced.removeListener(this);
        }

        Position stored = new Position(pos);
        elementToPos.put(e, stored);
        posToElement.put(stored, e);

        e.addListener(this);
        fireAddedElement(e);

        if (replaced != null) {

            fireRemoveElement(replaced, stored.getI(), stored.getJ());
        }
        return true;
    }

    @Override
    /**
     * Retire un élément du plateau.
     * @param e l'élément concerné
     */
    public boolean removeElement(BoardElement e) {

        Position pos = elementToPos.remove(e);

        if (pos == null) {

            return false;
        }

        posToElement.remove(pos);

        e.removeListener(this);

        fireRemoveElement(e, pos.getI(), pos.getJ());
        return true;
    }

    @Override
    /**
     * Réagit à une modification du modèle observé.
     * @param source la source ayant modifié le modèle
     */
    public void modelUpdate(Object source) {
        fireChangement();
    }

    private void checkPosition(Position pos) {

        if (pos == null) {

            throw new NullPointerException(NULL_POSITION_MESSAGE);
        }

        // i = ligne, j = colonne
        boolean inside = pos.getI() >= 0 && pos.getI() < rowSize
                && pos.getJ() >= 0 && pos.getJ() < columnSize;

        if (!inside) {

            throw new IllegalArgumentException(POSITION_OUT_OF_BOARD_MESSAGE + pos);
        }
    
    }
}