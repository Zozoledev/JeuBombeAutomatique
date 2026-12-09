package mocks;

import model.orders.OrderMaker;

/**
 * Mock d'un ordre : renvoie toujours le même élément (next), nextCount fois,
 * et retient les appels reçus. La taille est une valeur fixée par le test.
 */
public class MockOrderMaker<T> implements OrderMaker<T> {

    public T next = null;
    public int nextCount = 0;
    public int size = 0;

    public int getNextCalls = 0;
    public int resetCalls = 0;
    public int addCalls = 0;
    public int removeCalls = 0;
    public T lastAdded = null;
    public T lastRemoved = null;

    @Override
    public T getNext() {
        getNextCalls++;
        return next;
    }

    @Override
    public boolean hasNext() {
        return getNextCalls < nextCount;
    }

    @Override
    public void add(T elm) {
        addCalls++;
        lastAdded = elm;
    }

    @Override
    public boolean remove(T elm) {
        removeCalls++;
        lastRemoved = elm;
        return true;
    }

    @Override
    public void reset() {
        resetCalls++;
    }

    @Override
    public int size() {
        return size;
    }
}
