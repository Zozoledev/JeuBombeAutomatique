package model.generators;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Random;

import mocks.MockEditableBoard;
import mocks.MockElement;
import model.board.BoardElement;
import model.entities.EnergyPotion;
import model.entities.Wall;

import static org.junit.jupiter.api.Assertions.*;

class RandomBoardGeneratorTest {

    private static final long SEED = 42;

    private MockEditableBoard board;
    private List<MockElement> players;

    @BeforeEach
    void setUp() {
        board = new MockEditableBoard(); // 2 x 3 = 6 cases
        players = List.of(new MockElement(), new MockElement());
    }

    private int count(Class<?> type) {
        int n = 0;
        for (BoardElement e : board.placedElements) {
            if (type.isInstance(e)) {
                n++;
            }
        }
        return n;
    }

    @Test
    void shouldRefuseNullArguments() {
        assertThrows(NullPointerException.class,
                () -> new RandomBoardGenerator(null, 0, 0, new Random(SEED)));
        assertThrows(NullPointerException.class,
                () -> new RandomBoardGenerator(players, 0, 0, null));
    }

    @Test
    void shouldRefuseNegativeCounts() {
        assertThrows(IllegalArgumentException.class,
                () -> new RandomBoardGenerator(players, -1, 0, new Random(SEED)));
        assertThrows(IllegalArgumentException.class,
                () -> new RandomBoardGenerator(players, 0, -1, new Random(SEED)));
    }

    @Test
    void shouldRefuseNullBoard() {
        RandomBoardGenerator generator = new RandomBoardGenerator(players, 0, 0, new Random(SEED));

        assertThrows(NullPointerException.class, () -> generator.generate(null));
    }

    @Test
    void shouldPlacePlayersWallsAndPotions() {
        new RandomBoardGenerator(players, 2, 1, new Random(SEED)).generate(board);

        assertEquals(5, board.placedElements.size());
        assertTrue(board.placedElements.containsAll(players));
        assertEquals(2, count(Wall.class));
        assertEquals(1, count(EnergyPotion.class));
    }

    @Test
    void shouldPlaceEachElementOnDifferentCell() {
        new RandomBoardGenerator(players, 2, 1, new Random(SEED)).generate(board);

        assertEquals(5, new HashSet<>(board.placedPositions).size());
    }

    @Test
    void shouldLimitWallsAndPotionsToFreeCells() {
        new RandomBoardGenerator(players, 10, 10, new Random(SEED)).generate(board);

        // 6 cases : 2 joueurs, puis 4 murs, plus de place pour les potions
        assertEquals(6, board.placedElements.size());
        assertEquals(4, count(Wall.class));
        assertEquals(0, count(EnergyPotion.class));
    }

    @Test
    void shouldPlaceNothingWhenNotEnoughCellsForPlayers() {
        board.occupant = new MockElement(); // toutes les cases paraissent occupées
        RandomBoardGenerator generator = new RandomBoardGenerator(players, 0, 0, new Random(SEED));

        assertThrows(IllegalStateException.class, () -> generator.generate(board));
        assertTrue(board.placedElements.isEmpty());
    }

    @Test
    void shouldGiveSameBoardWithSameSeed() {
        MockEditableBoard other = new MockEditableBoard();

        new RandomBoardGenerator(players, 2, 1, new Random(SEED)).generate(board);
        new RandomBoardGenerator(players, 2, 1, new Random(SEED)).generate(other);

        assertEquals(board.placedPositions, other.placedPositions);
    }

    @Test
    void shouldFailWhenBoardRefusesElement() {
        board.addResult = false;
        RandomBoardGenerator generator = new RandomBoardGenerator(players, 0, 0, new Random(SEED));

        assertThrows(IllegalStateException.class, () -> generator.generate(board));
    }
}
