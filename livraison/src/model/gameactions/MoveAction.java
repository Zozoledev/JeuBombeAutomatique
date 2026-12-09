package model.gameactions;
import model.board.BoardElement;
import model.board.EditableGameBoard;
import model.board.Position;

/** Représente un élément du modèle du jeu. */
public class MoveAction implements GameAction {
    private BoardElement toMove;
    private int di;
    private int dj;
    private EditableGameBoard board;

    /**
     * Construit l’élément correspondant.
     * @param di le déplacement vertical
     * @param dj le déplacement horizontal
     * @param toMove l'entité à déplacer
     * @param board le plateau sur lequel l'action est réalisée
     */
    public MoveAction(int di, int dj, BoardElement toMove, EditableGameBoard board) {
        this.di = di;
        this.dj = dj;
        this.toMove = toMove;
        this.board = board;
    }

    /**
     * Retourne le déplacement vertical de l'action.
     */
    public int getDi() {
        return di;
    }
    /**
     * Retourne le déplacement horizontal de l'action.
     */
    public int getDj() {
        return dj;
    }
    /**
     * Retourne l'entité déplacée par l'action.
     */
    public BoardElement getToMove() {
        return toMove;
    }

    @Override
    /**
     * Indique si l'action peut être réalisée dans son état actuel.
     */
    public boolean isValid(){
        Position currentPosition = board.getPositionOf(toMove);
        if(currentPosition == null){
            return false;
        }
        int newI = currentPosition.getI()+di;
        int newJ = currentPosition.getJ()+dj;


        // i = ligne, j = colonne
        if(newI < 0 || newI >= board.getRowSize() || newJ < 0 || newJ >= board.getColumnSize()){
            return false;
        }
        BoardElement occupant = board.getElementAt(new Position(newI,newJ));

        return occupant == null || occupant.isPassable();
    }

    @Override
    /**
     * Exécute l'action.
     */
    public void execute() {
        if(isValid()){
            Position currentPosition = board.getPositionOf(toMove);
            Position targetPosition = new Position(currentPosition.getI()+di,currentPosition.getJ()+dj);
            board.removeElement(toMove);
            board.addElementAt(toMove,targetPosition);
        }
    }
}
