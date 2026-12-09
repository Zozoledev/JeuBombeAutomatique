package model.board;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import mocks.MockElement;
import mocks.MockPosition;

import static org.junit.jupiter.api.Assertions.*;

class DoubleMapBoardTest {

    private DoubleMapBoard board;
    private MockElement element;
    private MockPosition pos;

    @BeforeEach
    void setUp() {
        board = new DoubleMapBoard(5, 4);
        element = new MockElement();
        pos = new MockPosition();
    }

    @Test
    void shouldReturnDimensions() {
        assertEquals(5, board.getRowSize());
        assertEquals(4, board.getColumnSize());
    }

    @Test
    void shouldRefuseInvalidDimensions() {
        assertThrows(IllegalArgumentException.class, () -> new DoubleMapBoard(0, 4));
        assertThrows(IllegalArgumentException.class, () -> new DoubleMapBoard(5, -1));
    }

    @Test
    void shouldBeEmptyAtStart() {
        assertNull(board.getElementAt(pos));
    }

    @Test
    void shouldAddElement() {
        assertTrue(board.addElementAt(element, pos));
        assertEquals(element, board.getElementAt(pos));
        assertEquals(pos, board.getPositionOf(element));
    }

    @Test
    void shouldKeepACopyOfThePosition() {
        board.addElementAt(element, pos);

        pos.setI(0);
        pos.setJ(0);

        MockPosition start = new MockPosition();
        assertEquals(start, board.getPositionOf(element));
        assertEquals(element, board.getElementAt(start));
        assertNull(board.getElementAt(pos));
    }

    @Test
    void shouldListenToAddedElement() {
        board.addElementAt(element, pos);

        assertEquals(1, element.addListenerCalls);
        assertSame(board, element.lastListener);
    }

    @Test
    void shouldNotAddSameElementTwice() {
        board.addElementAt(element, pos);

        assertFalse(board.addElementAt(element, MockPosition.far()));
        assertEquals(1, element.addListenerCalls);
    }

    @Test
    void shouldReplaceElementOnOccupiedPosition() {
        MockElement other = new MockElement();
        board.addElementAt(element, pos);

        board.addElementAt(other, pos);

        assertEquals(other, board.getElementAt(pos));
        assertNull(board.getPositionOf(element));
        assertEquals(1, element.removeListenerCalls);
    }

    @Test
    void shouldRemoveElement() {
        board.addElementAt(element, pos);

        assertTrue(board.removeElement(element));
        assertNull(board.getElementAt(pos));
        assertNull(board.getPositionOf(element));
        assertEquals(1, element.removeListenerCalls);
        assertSame(board, element.lastListener);
    }

    @Test
    void shouldNotRemoveAbsentElement() {
        assertFalse(board.removeElement(element));
        assertEquals(0, element.removeListenerCalls);
    }

    @Test
    void shouldReturnNullPositionForAbsentElement() {
        assertNull(board.getPositionOf(element));
    }

    @Test
    void shouldRefusePositionOutOfBoard() {
        assertThrows(IllegalArgumentException.class,
                () -> board.addElementAt(element, MockPosition.outOfBoard()));
        assertThrows(IllegalArgumentException.class,
                () -> board.getElementAt(MockPosition.negative()));
        assertEquals(0, element.addListenerCalls);
    }

    @Test
    void shouldRefuseNullArguments() {
        assertThrows(NullPointerException.class,
                () -> board.addElementAt(null, pos));
        assertThrows(NullPointerException.class,
                () -> board.addElementAt(element, null));
    }
}
