package mocks;

import model.gameactions.GameAction;

/**
 * Mock d'une action : validité fixée par le test, compte ses appels à execute.
 */
public class MockGameAction implements GameAction {

    public boolean valid = true;
    public int executeCalls = 0;

    @Override
    public boolean isValid() {
        return valid;
    }

    @Override
    public void execute() {
        executeCalls++;
    }
}
