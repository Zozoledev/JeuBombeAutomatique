package mocks;

import model.actionfactories.ActionFactory;
import model.actionfactories.Direction;
import model.board.BoardElement;
import model.board.EditableGameBoard;
import model.gameactions.GameAction;

/**
 * Mock d'une fabrique d'actions : renvoie toujours la même action
 * et retient les arguments du dernier appel.
 */
public class MockActionFactory implements ActionFactory {

    public GameAction action = new MockGameAction();

    public int createCalls = 0;
    public EditableGameBoard lastBoard = null;
    public BoardElement lastActor = null;
    public Direction lastDirection = null;

    @Override
    public GameAction create(EditableGameBoard board, BoardElement actor, Direction direction) {
        createCalls++;
        lastBoard = board;
        lastActor = actor;
        lastDirection = direction;
        return action;
    }
}
