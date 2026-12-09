package model.gameactions;

import model.board.BoardElement;
import model.board.EditableGameBoard;
import model.board.Position;
import model.stats.StatHolder;

/** Représente un élément du modèle du jeu. */
public class PlaceAction implements GameAction {
    private final int di;
    private final int dj;
    private final EntityFactory factoryForToPlace;
    private final StatHolder whoPlaces;
    private final EditableGameBoard board;

    /**
     * Construit l’élément correspondant.
     * @param di le déplacement vertical
     * @param dj le déplacement horizontal
     * @param factoryForToPlace la fabrique de l'entité à poser
     * @param whoPlaces l'acteur qui pose l'entité
     * @param board le plateau sur lequel l'action est réalisée
     */
    public PlaceAction(int di, int dj, EntityFactory factoryForToPlace, StatHolder whoPlaces, EditableGameBoard board) {
        this.di = di;
        this.dj = dj;
        this.factoryForToPlace = factoryForToPlace;
        this.whoPlaces = whoPlaces;
        this.board = board;
    }

    @Override
    /**
     * Indique si l'action peut être réalisée dans son état actuel.
     */
    public boolean isValid() {
        if (factoryForToPlace == null || !(whoPlaces instanceof BoardElement) || board == null) {
            return false;
        }

        Position origin = board.getPositionOf((BoardElement) whoPlaces);
        if (origin == null) {
            return false;
        }

        int targetI = origin.getI() + di;
        int targetJ = origin.getJ() + dj;

        // i = ligne, j = colonne
        if (targetI < 0 || targetI >= board.getRowSize() || targetJ < 0 || targetJ >= board.getColumnSize()) {
            return false;
        }

        BoardElement occupant = board.getElementAt(new Position(targetI, targetJ));
        return occupant == null;
    }

    @Override
    /**
     * Exécute l'action.
     */
    public void execute() {
        if (isValid()) {

            Position origin = board.getPositionOf((BoardElement) whoPlaces);
            int targetI = origin.getI() + di;
            int targetJ = origin.getJ() + dj;

            BoardElement toPlace = factoryForToPlace.createBordElement(board, (BoardElement) whoPlaces);
            board.addElementAt(toPlace, new Position(targetI, targetJ));
        }
    }
}