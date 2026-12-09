package model.entities;

import model.board.GameBoard;
import model.engine.ActionMaker;
import model.gameactions.GameAction;

/** Définit le contrat utilisé par le modèle du jeu. */
public interface ActionProvider {

    GameAction getNextAction(ActionMaker actor, GameBoard board);
}
