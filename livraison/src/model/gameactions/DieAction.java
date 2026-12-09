package model.gameactions;

import model.board.BoardElement;
import model.board.EditableGameBoard;

/** Représente un élément du modèle du jeu. */
public class DieAction implements GameAction{
    private EditableGameBoard board;
    private BoardElement toDie;

    /**
     * Construit l’élément correspondant.
     * @param board le plateau sur lequel l'action est réalisée
     * @param toDie l'entité à retirer
     */
    public DieAction(EditableGameBoard board, BoardElement toDie){
        this.board=board;
        this.toDie=toDie;
    }

    @Override
    /**
     * Indique si l'action peut être réalisée dans son état actuel.
     */
    public boolean isValid() {
        if(toDie== null || board== null || board.getPositionOf(toDie)== null){
            return false;
        }

        return true;
    }

    @Override
    /**
     * Exécute l'action.
     */
    public void execute() {
        if(isValid()){
            board.removeElement(toDie);
        }
    }
}
