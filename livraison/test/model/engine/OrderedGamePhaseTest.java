package model.engine;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import mocks.MockActionMaker;
import mocks.MockElement;
import mocks.MockGameBoard;
import mocks.MockOrderMaker;

import static org.junit.jupiter.api.Assertions.*;

class OrderedGamePhaseTest {

    private MockGameBoard board;
    private MockOrderMaker<MockActionMaker> order;
    private MockActionMaker actor;
    private OrderedGamePhase<MockActionMaker> phase;

    @BeforeEach
    void setUp() {
        board = new MockGameBoard();
        order = new MockOrderMaker<>();
        actor = new MockActionMaker();
        phase = new OrderedGamePhase<>(MockActionMaker.class, board, 0, order);
    }

    @Test
    void shouldRefuseNullArguments() {
        assertThrows(NullPointerException.class,
                () -> new OrderedGamePhase<>(null, board, 0, order));
        assertThrows(NullPointerException.class,
                () -> new OrderedGamePhase<>(MockActionMaker.class, null, 0, order));
        assertThrows(NullPointerException.class,
                () -> new OrderedGamePhase<>(MockActionMaker.class, board, 0, null));
    }

    @Test
    void shouldRefuseNegativePause() {
        assertThrows(IllegalArgumentException.class,
                () -> new OrderedGamePhase<>(MockActionMaker.class, board, -1, order));
    }

    @Test
    void shouldListenToBoard() {
        assertSame(phase, board.matrixListener);
    }

    @Test
    void shouldResetOrderAtStartOfPhase() {
        phase.executePhase();

        assertEquals(1, order.resetCalls);
    }

    @Test
    void shouldMakeEachActorPlay() {
        order.next = actor;
        order.nextCount = 2;

        phase.executePhase();

        assertEquals(2, actor.makeActionCalls);
    }

    @Test
    void shouldDoNothingWithoutActors() {
        phase.executePhase();

        assertEquals(0, order.getNextCalls);
    }

    @Test
    void shouldAddActorOfRightType() {
        phase.addedElement(actor);

        assertEquals(1, order.addCalls);
        assertSame(actor, order.lastAdded);
    }

    @Test
    void shouldIgnoreAddedElementOfOtherType() {
        phase.addedElement(new MockElement());

        assertEquals(0, order.addCalls);
    }

    @Test
    void shouldRemoveActorOfRightType() {
        phase.removedElement(actor, 0, 0);
        phase.size(); // confirme les retraits en attente

        assertEquals(1, order.removeCalls);
        assertSame(actor, order.lastRemoved);
    }

    @Test
    void shouldIgnoreRemovedElementOfOtherType() {
        phase.removedElement(new MockElement(), 0, 0);
        phase.size();

        assertEquals(0, order.removeCalls);
    }

    @Test
    void shouldRemoveActorBeforePlaying() {
        phase.removedElement(actor, 0, 0);

        phase.executePhase();

        assertEquals(1, order.removeCalls);
    }

    @Test
    void shouldKeepActorWhenItMoves() {
        // déplacement : retiré puis rajouté
        phase.removedElement(actor, 0, 0);
        phase.addedElement(actor);
        phase.size();

        assertEquals(0, order.removeCalls);
        assertEquals(0, order.addCalls);
    }

    @Test
    void shouldReturnSizeOfOrder() {
        order.size = 3;

        assertEquals(3, phase.size());
    }
}
