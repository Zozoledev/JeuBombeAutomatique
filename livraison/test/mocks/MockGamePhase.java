package mocks;

import java.util.List;

import model.engine.ActionMaker;
import model.engine.GamePhase;

/**
 * Mock d'une phase : taille fixée par le test, qui passe à sizeAfterExecute quand la phase joue.
 * Compte ses appels à executePhase et s'inscrit dans log (si donné) pour vérifier l'ordre des phases.
 */
public class MockGamePhase implements GamePhase<ActionMaker> {

    public int size = 0;
    public int sizeAfterExecute = 0;
    public int executeCalls = 0;
    public List<MockGamePhase> log = null;

    @Override
    public void executePhase() {
        executeCalls++;
        size = sizeAfterExecute;
        if (log != null) {
            log.add(this);
        }
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void add(ActionMaker t) {
    }

    @Override
    public void remove(ActionMaker t) {
    }

    @Override
    public void addedElement(Object e) {
    }

    @Override
    public void removedElement(Object e, int i, int j) {
    }

    @Override
    public void modelUpdate(Object source) {
    }
}
