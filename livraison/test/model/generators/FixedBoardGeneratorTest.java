package model.generators;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import mocks.MockEditableBoard;
import mocks.MockElement;
import mocks.MockPosition;
import model.entities.EnergyPotion;
import model.entities.Wall;

import static org.junit.jupiter.api.Assertions.*;

class FixedBoardGeneratorTest {

    // même taille que MockEditableBoard : 2 lignes x 3 colonnes
    // le mur est en (1, 2) : la position de départ de MockPosition
    private static final List<String> LEVEL = List.of(
            "P+.",
            "P.#"
    );

    private MockEditableBoard board;
    private MockElement player1;
    private MockElement player2;

    @BeforeEach
    void setUp() {
        board = new MockEditableBoard();
        player1 = new MockElement();
        player2 = new MockElement();
    }

    @Test
    void shouldRefuseNullArguments() {
        assertThrows(NullPointerException.class, () -> new FixedBoardGenerator(null, LEVEL));
        assertThrows(NullPointerException.class, () -> new FixedBoardGenerator(List.of(), null));
    }

    @Test
    void shouldRefuseEmptyLevel() {
        assertThrows(IllegalArgumentException.class,
                () -> new FixedBoardGenerator(List.of(), List.of()));
    }

    @Test
    void shouldRefuseRowsOfDifferentLength() {
        assertThrows(IllegalArgumentException.class,
                () -> new FixedBoardGenerator(List.of(), List.of("P#.", "+.")));
    }

    @Test
    void shouldRefuseUnknownCharacter() {
        assertThrows(IllegalArgumentException.class,
                () -> new FixedBoardGenerator(List.of(), List.of("P#X")));
    }

    @Test
    void shouldRefuseTooManyPlayers() {
        assertThrows(IllegalArgumentException.class,
                () -> new FixedBoardGenerator(
                        List.of(player1, player2, new MockElement()), LEVEL));
    }

    @Test
    void shouldReturnLevelDimensions() {
        FixedBoardGenerator generator = new FixedBoardGenerator(List.of(), LEVEL);

        assertEquals(2, generator.getRowCount());
        assertEquals(3, generator.getColumnCount());
    }

    @Test
    void shouldPlaceWallAndPotion() {
        new FixedBoardGenerator(List.of(player1, player2), LEVEL).generate(board);

        // ordre de lecture : P (0,0), + (0,1), P (1,0), # (1,2)
        assertEquals(4, board.placedElements.size());
        assertInstanceOf(EnergyPotion.class, board.placedElements.get(1));
        assertEquals(MockPosition.rightOfOrigin(), board.placedPositions.get(1));
        assertInstanceOf(Wall.class, board.placedElements.get(3));
        assertEquals(new MockPosition(), board.placedPositions.get(3));
    }

    @Test
    void shouldLeaveExtraPlayerSpotsEmpty() {
        new FixedBoardGenerator(List.of(player1), LEVEL).generate(board);

        // le mur, la potion et un seul joueur
        assertEquals(3, board.placedElements.size());

        // le joueur est sur la première case P, la deuxième reste vide
        int index = board.placedElements.indexOf(player1);
        assertEquals(MockPosition.origin(), board.placedPositions.get(index));
        assertFalse(board.placedPositions.contains(MockPosition.belowOrigin()));
    }

    @Test
    void shouldRefuseNullBoard() {
        FixedBoardGenerator generator = new FixedBoardGenerator(List.of(), LEVEL);

        assertThrows(NullPointerException.class, () -> generator.generate(null));
    }

    @Test
    void shouldRefuseBoardOfWrongSize() {
        FixedBoardGenerator generator = new FixedBoardGenerator(List.of(), List.of("P#"));

        assertThrows(IllegalArgumentException.class, () -> generator.generate(board));
    }

    @Test
    void shouldPlaceNothingWhenCellIsOccupied() {
        board.occupant = new MockElement();
        FixedBoardGenerator generator = new FixedBoardGenerator(List.of(player1), LEVEL);

        assertThrows(IllegalStateException.class, () -> generator.generate(board));
        assertTrue(board.placedElements.isEmpty());
    }

    @Test
    void shouldFailWhenBoardRefusesElement() {
        board.addResult = false;
        FixedBoardGenerator generator = new FixedBoardGenerator(List.of(player1), LEVEL);

        assertThrows(IllegalStateException.class, () -> generator.generate(board));
    }
}
