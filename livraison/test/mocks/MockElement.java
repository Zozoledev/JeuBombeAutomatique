package mocks;

import java.util.Set;

import model.board.BoardElement;
import util.observer.ModelListener;

/**
 * Mock d'un élément du plateau :
 * pas de propriétaires par défaut (le test peut les changer),
 * retient les abonnements et désabonnements reçus.
 */
public class MockElement implements BoardElement {

    public Set<BoardElement> owners = null;

    public int addListenerCalls = 0;
    public int removeListenerCalls = 0;
    public ModelListener lastListener = null;

    @Override
    public Set<BoardElement> getOwners() {
        return owners;
    }

    @Override
    public boolean isPassable() {
        return true;
    }

    @Override
    public void addListener(ModelListener l) {
        addListenerCalls++;
        lastListener = l;
    }

    @Override
    public void removeListener(ModelListener l) {
        removeListenerCalls++;
        lastListener = l;
    }
}
