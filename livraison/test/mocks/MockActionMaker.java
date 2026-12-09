package mocks;

import java.util.Map;

import model.actionfactories.ActionKey;
import model.engine.ActionMaker;
import model.gameactions.GameAction;

/**
 * Mock d'un acteur : compte ses appels à makeAction, n'a aucune action.
 */
public class MockActionMaker implements ActionMaker {

    public int makeActionCalls = 0;

    @Override
    public void makeAction() {
        makeActionCalls++;
    }

    @Override
    public Map<ActionKey, GameAction> getAvailableActions() {
        return Map.of();
    }
}
