package model.engine;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import mocks.MockGamePhase;

import static org.junit.jupiter.api.Assertions.*;

class GameEngineTest {

    private MockGamePhase main;
    private MockGamePhase other;
    private GameEngine engine;

    @BeforeEach
    void setUp() {
        main = new MockGamePhase();
        other = new MockGamePhase();
        main.size = 2;
        main.sizeAfterExecute = 2;
        engine = new GameEngine(List.of(main, other), 0);
    }

    @Test
    void shouldRefuseNullList() {
        assertThrows(NullPointerException.class, () -> new GameEngine(null, 0));
    }

    @Test
    void shouldRefuseNullPhase() {
        assertThrows(NullPointerException.class,
                () -> new GameEngine(Arrays.asList(main, null), 0));
    }

    @Test
    void shouldRefuseBadMainIndex() {
        assertThrows(IllegalArgumentException.class, () -> new GameEngine(List.of(main), -1));
        assertThrows(IllegalArgumentException.class, () -> new GameEngine(List.of(main), 1));
    }

    @Test
    void shouldNotBeOverWithTwoActors() {
        assertFalse(engine.isOver());
    }

    @Test
    void shouldBeOverWithOneActor() {
        main.size = 1;

        assertTrue(engine.isOver());
    }

    @Test
    void shouldBeOverWithNoActor() {
        main.size = 0;

        assertTrue(engine.isOver());
    }

    @Test
    void shouldExecuteEachPhaseOnceInOrder() {
        List<MockGamePhase> log = new ArrayList<>();
        main.log = log;
        other.log = log;

        engine.executeRound();

        assertEquals(List.of(main, other), log);
    }

    @Test
    void shouldStopRoundWhenGameEnds() {
        main.sizeAfterExecute = 1;

        engine.executeRound();

        assertEquals(1, main.executeCalls);
        assertEquals(0, other.executeCalls);
    }

    @Test
    void shouldNotExecuteRoundWhenAlreadyOver() {
        main.size = 1;

        engine.executeRound();

        assertEquals(0, main.executeCalls);
        assertEquals(0, other.executeCalls);
    }

    @Test
    void shouldRunUntilGameEnds() {
        main.sizeAfterExecute = 1;

        engine.run();

        assertTrue(engine.isOver());
        assertEquals(1, main.executeCalls);
    }
}
