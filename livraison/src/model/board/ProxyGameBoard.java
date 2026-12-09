package model.board;

import java.util.Set;

import model.observer.AbstractListanableMatrix;
import model.observer.MatrixListener;

/** Représente un élément du modèle du jeu. */
public class ProxyGameBoard extends AbstractListanableMatrix
        implements GameBoard, MatrixListener {

    private final GameBoard board;
    private final BoardElement viewer;

    private final static String BOARD_NULL_MESSAGE = "The board cannot be null.";
    private final static String VIEWER_NULL_MESSAGE = "The viewer cannot be null";

    /**
     * Construit l’élément correspondant.
     * @param board le plateau sur lequel l'action est réalisée
     * @param viewer l'acteur qui consulte le plateau
     */
    public ProxyGameBoard(GameBoard board, BoardElement viewer) {
        
        if (board == null) {
        
            throw new NullPointerException(BOARD_NULL_MESSAGE);
        }
        
        if (viewer == null) {
        
            throw new NullPointerException(VIEWER_NULL_MESSAGE);
        }
        
        this.board = board;
        this.viewer = viewer;
        board.addListener(this);
    }

    private boolean isVisible(Object o) {
        
        if (!(o instanceof BoardElement)) {
        
            return false;
        }
        
        Set<BoardElement> owners = ((BoardElement) o).getOwners();
        return owners == null || owners.contains(viewer);
    }

    @Override
    /**
     * Retourne l'entité présente à la position indiquée.
     * @param pos la position concernée
     */
    public BoardElement getElementAt(Position pos) {
        
        BoardElement e = board.getElementAt(pos);
        return isVisible(e) ? e : null;
    }

    @Override
    /**
     * Retourne la position de l'entité sur le plateau.
     * @param element l'élément à ajouter ou retirer
     */
    public Position getPositionOf(BoardElement element) {
        return isVisible(element) ? board.getPositionOf(element) : null;
    }

    @Override
    /**
     * Retourne le nombre de lignes du plateau.
     */
    public int getRowSize() {
        return board.getRowSize();
    }

    @Override
    /**
     * Retourne le nombre de colonnes du plateau.
     */
    public int getColumnSize() {
        return board.getColumnSize();
    }

    @Override
    /**
     * Réagit à l'ajout d'un élément dans la matrice.
     * @param e l'élément concerné
     */
    public void addedElement(Object e) {
        
        if (isVisible(e)) {
        
            fireAddedElement(e);
        }
    }

    @Override
    /**
     * Réagit au retrait d'un élément de la matrice.
     * @param e l'élément concerné
     * @param i la ligne
     * @param j la colonne
     */
    public void removedElement(Object e, int i, int j) {
        
        if (isVisible(e)) {
        
            fireRemoveElement(e, i, j);
        }
    }

    @Override
    /**
     * Réagit à une modification du modèle observé.
     * @param source la source ayant modifié le modèle
     */
    public void modelUpdate(Object source) {
        fireChangement();
    }
}