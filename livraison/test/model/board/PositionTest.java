package model.board;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PositionTest {

    @Test
    void shouldReturnRowAndColumn() {
        Position pos = new Position(2, 3);

        assertEquals(2, pos.getI());
        assertEquals(3, pos.getJ());
    }

    @Test
    void shouldCopyPosition() {
        Position original = new Position(1, 4);
        Position copy = new Position(original);

        assertEquals(original, copy);
        assertNotSame(original, copy);
    }

    @Test
    void shouldChangeRowAndColumn() {
        Position pos = new Position(0, 0);
        pos.setI(5);
        pos.setJ(6);

        assertEquals(5, pos.getI());
        assertEquals(6, pos.getJ());
    }

    @Test
    void shouldBeEqualWhenSameCoordinates() {
        Position a = new Position(1, 2);
        Position b = new Position(1, 2);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void shouldNotBeEqualWhenDifferentCoordinates() {
        assertNotEquals(new Position(1, 2), new Position(2, 1));
    }

    @Test
    void shouldDisplayCoordinates() {
        assertEquals("(1, 2)", new Position(1, 2).toString());
    }
}
