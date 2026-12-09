package model.actionfactories;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import mocks.MockActionFactory;
import mocks.MockEditableBoard;
import mocks.MockElement;
import model.gameactions.GameAction;

import static org.junit.jupiter.api.Assertions.*;

class ActionRegistryTest {

    private ActionRegistry registry;
    private MockActionFactory factory;
    private MockEditableBoard board;
    private MockElement actor;

    @BeforeEach
    void setUp() {
        registry = new ActionRegistry(new HashMap<>());
        factory = new MockActionFactory();
        board = new MockEditableBoard();
        actor = new MockElement();
    }

    @Test
    void shouldBeEmptyAtStart() {
        assertNull(registry.get(ActionType.MOVE));
        assertTrue(registry.getDirections(ActionType.MOVE).isEmpty());
    }

    @Test
    void shouldRegisterFactoryWithDirections() {
        registry.register(ActionType.MOVE, Direction.CARDINALS, factory);

        assertSame(factory, registry.get(ActionType.MOVE));
        assertEquals(Direction.CARDINALS, registry.getDirections(ActionType.MOVE));
    }

    @Test
    void shouldRegisterFactoryWithoutDirection() {
        registry.register(ActionType.WAIT, factory);

        assertEquals(List.of(Direction.NONE), registry.getDirections(ActionType.WAIT));
    }

    @Test
    void shouldCreateActionWithFactory() {
        registry.register(ActionType.MOVE, Direction.CARDINALS, factory);

        GameAction action = registry.create(ActionType.MOVE, Direction.UP, board, actor);

        assertSame(factory.action, action);
        assertSame(board, factory.lastBoard);
        assertSame(actor, factory.lastActor);
        assertEquals(Direction.UP, factory.lastDirection);
    }

    @Test
    void shouldCreateActionWithoutDirection() {
        registry.register(ActionType.WAIT, factory);

        registry.create(ActionType.WAIT, board, actor);

        assertEquals(Direction.NONE, factory.lastDirection);
    }

    @Test
    void shouldRefuseUnknownType() {
        assertThrows(IllegalArgumentException.class,
                () -> registry.create(ActionType.MOVE, Direction.UP, board, actor));
    }

    @Test
    void shouldRefuseForbiddenDirection() {
        registry.register(ActionType.MOVE, Direction.CARDINALS, factory);

        assertThrows(IllegalArgumentException.class,
                () -> registry.create(ActionType.MOVE, Direction.UP_LEFT, board, actor));
        assertEquals(0, factory.createCalls);
    }

    @Test
    void shouldCreateActionInEveryDirection() {
        registry.register(ActionType.MOVE, Direction.CARDINALS, factory);

        Map<ActionKey, GameAction> actions = registry.createAll(ActionType.MOVE, board, actor);

        assertEquals(4, actions.size());
        assertEquals(4, factory.createCalls);
        for (Direction d : Direction.CARDINALS) {
            assertTrue(actions.containsKey(new ActionKey(ActionType.MOVE, d)));
        }
    }

    @Test
    void shouldCreateNothingForUnknownType() {
        assertTrue(registry.createAll(ActionType.MOVE, board, actor).isEmpty());
    }

    @Test
    void shouldReplaceFactoryRegisteredTwice() {
        MockActionFactory other = new MockActionFactory();
        registry.register(ActionType.MOVE, Direction.CARDINALS, factory);

        registry.register(ActionType.MOVE, Direction.AROUND, other);

        assertSame(other, registry.get(ActionType.MOVE));
        assertEquals(Direction.AROUND, registry.getDirections(ActionType.MOVE));
    }
}
