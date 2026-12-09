package model.actionfactories;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ActionKeyTest {

    @Test
    void shouldReturnTypeAndDirection() {
        ActionKey key = new ActionKey(ActionType.MOVE, Direction.UP);

        assertEquals(ActionType.MOVE, key.type());
        assertEquals(Direction.UP, key.direction());
    }

    @Test
    void shouldRefuseNullArguments() {
        assertThrows(NullPointerException.class, () -> new ActionKey(null, Direction.UP));
        assertThrows(NullPointerException.class, () -> new ActionKey(ActionType.MOVE, null));
    }

    @Test
    void shouldCreateKeyWithoutDirection() {
        assertEquals(new ActionKey(ActionType.WAIT, Direction.NONE), ActionKey.of(ActionType.WAIT));
    }

    @Test
    void shouldBeEqualWithSameTypeAndDirection() {
        ActionKey a = new ActionKey(ActionType.MOVE, Direction.UP);
        ActionKey b = new ActionKey(ActionType.MOVE, Direction.UP);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void shouldNotBeEqualWithDifferentDirection() {
        assertNotEquals(new ActionKey(ActionType.MOVE, Direction.UP),
                new ActionKey(ActionType.MOVE, Direction.DOWN));
    }
}
