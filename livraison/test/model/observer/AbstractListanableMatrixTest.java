package model.observer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AbstractListanableMatrixTest {

    /** Matrice de test : rend les méthodes fire... appelables. */
    private static class TestMatrix extends AbstractListanableMatrix {

        void added(Object e) {
            fireAddedElement(e);
        }

        void removed(Object e, int i, int j) {
            fireRemoveElement(e, i, j);
        }
    }

    /** Écouteur de test : retient ce qu'il a reçu. */
    private static class TestListener implements MatrixListener {

        Object lastAdded;
        Object lastRemoved;
        int lastI;
        int lastJ;
        int updates;

        @Override
        public void addedElement(Object e) {
            lastAdded = e;
        }

        @Override
        public void removedElement(Object e, int i, int j) {
            lastRemoved = e;
            lastI = i;
            lastJ = j;
        }

        @Override
        public void modelUpdate(Object source) {
            updates++;
        }
    }

    private TestMatrix matrix;
    private TestListener listener;

    @BeforeEach
    void setUp() {
        matrix = new TestMatrix();
        listener = new TestListener();
        matrix.addListener(listener);
    }

    @Test
    void addedElementIsNotified() {
        matrix.added("A");

        assertEquals("A", listener.lastAdded);
        assertEquals(1, listener.updates);
    }

    @Test
    void removedElementIsNotifiedWithPosition() {
        matrix.removed("A", 2, 3);

        assertEquals("A", listener.lastRemoved);
        assertEquals(2, listener.lastI);
        assertEquals(3, listener.lastJ);
        assertEquals(1, listener.updates);
    }

    @Test
    void allListenersAreNotified() {
        TestListener other = new TestListener();
        matrix.addListener(other);

        matrix.added("A");

        assertEquals("A", listener.lastAdded);
        assertEquals("A", other.lastAdded);
    }

    @Test
    void removedListenerIsNotNotifiedAnymore() {
        matrix.removeListener(listener);

        matrix.added("A");

        assertNull(listener.lastAdded);
        assertEquals(0, listener.updates);
    }

    @Test
    void addingNullListenerThrows() {
        assertThrows(NullPointerException.class, () -> matrix.addListener((MatrixListener) null));
    }
}
