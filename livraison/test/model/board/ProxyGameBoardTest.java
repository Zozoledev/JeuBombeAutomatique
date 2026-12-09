package model.board;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import mocks.MockElement;
import mocks.MockGameBoard;
import mocks.MockPosition;

import static org.junit.jupiter.api.Assertions.*;

class ProxyGameBoardTest {

    private MockGameBoard board;
    private MockElement viewer;
    private MockElement otherPlayer;
    private MockElement element;
    private ProxyGameBoard proxy;

    @BeforeEach
    void setUp() {
        board = new MockGameBoard();
        viewer = new MockElement();
        otherPlayer = new MockElement();
        element = new MockElement();
        proxy = new ProxyGameBoard(board, viewer);
    }

    @Test
    void shouldRefuseNullArguments() {
        assertThrows(NullPointerException.class, () -> new ProxyGameBoard(null, viewer));
        assertThrows(NullPointerException.class, () -> new ProxyGameBoard(board, null));
    }

    @Test
    void shouldListenToBoard() {
        assertSame(proxy, board.matrixListener);
    }

    @Test
    void shouldHaveSameDimensionsAsBoard() {
        assertEquals(MockGameBoard.ROWS, proxy.getRowSize());
        assertEquals(MockGameBoard.COLUMNS, proxy.getColumnSize());
    }

    @Test
    void shouldSeeElementWithoutOwners() {
        board.element = element;

        assertEquals(element, proxy.getElementAt(new MockPosition()));
        assertEquals(new MockPosition(), proxy.getPositionOf(element));
    }

    @Test
    void shouldSeeOwnElement() {
        element.owners = Set.of(viewer);
        board.element = element;

        assertEquals(element, proxy.getElementAt(new MockPosition()));
        assertEquals(new MockPosition(), proxy.getPositionOf(element));
    }

    @Test
    void shouldNotSeeElementOfOtherPlayer() {
        element.owners = Set.of(otherPlayer);
        board.element = element;

        assertNull(proxy.getElementAt(new MockPosition()));
        assertNull(proxy.getPositionOf(element));
    }

    @Test
    void shouldReturnNullOnEmptyPosition() {
        assertNull(proxy.getElementAt(new MockPosition()));
    }
}
