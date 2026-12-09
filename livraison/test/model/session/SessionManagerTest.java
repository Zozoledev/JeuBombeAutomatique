package model.session;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.ArrayList;

import mocks.MockElement;
import mocks.MockGameBoard;
import mocks.MockProxyHolder;
import model.board.GameBoard;

import static org.junit.jupiter.api.Assertions.*;

class SessionManagerTest {

    private MockGameBoard board;
    private SessionManager session;
    private MockProxyHolder actor;

    @BeforeEach
    void setUp() {
        board = new MockGameBoard();
        session = new SessionManager(board);
        actor = new MockProxyHolder();
    }

    @Test
    void shouldRefuseNullBoard() {
        assertThrows(NullPointerException.class, () -> new SessionManager(null));
    }

    @Test
    void shouldReturnMainBoard() {
        assertSame(board, session.getMainBoard());
    }

    @Test
    void shouldListenToMainBoard() {
        assertSame(session, board.matrixListener);
    }

    @Test
    void shouldHaveNoProxyAtStart() {
        assertTrue(session.getAllProxys().isEmpty());
        assertNull(session.getProxy(actor));
    }

    @Test
    void shouldRegisterProxyOfAddedActor() {
        session.addedElement(actor);

        assertSame(actor.proxy, session.getProxy(actor));
        assertEquals(1, session.getAllProxys().size());
    }

    @Test
    void shouldIgnoreElementWithoutProxy() {
        session.addedElement(new MockElement());

        assertTrue(session.getAllProxys().isEmpty());
    }

    @Test
    void shouldIgnoreActorWithNullProxy() {
        actor.proxy = null;

        session.addedElement(actor);

        assertNull(session.getProxy(actor));
        assertTrue(session.getAllProxys().isEmpty());
    }

    @Test
    void shouldKeepProxyOfRemovedActor() {
        session.addedElement(actor);

        session.removedElement(actor, 0, 0);

        assertSame(actor.proxy, session.getProxy(actor));
    }

    @Test
    void shouldNotAllowModifyingProxies() {
        session.addedElement(actor);

        assertThrows(UnsupportedOperationException.class,
                () -> session.getAllProxys().clear());
    }
}
