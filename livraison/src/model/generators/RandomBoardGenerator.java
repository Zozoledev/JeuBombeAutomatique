package model.generators;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Random;

import model.board.BoardElement;
import model.board.BoardGenerator;
import model.board.EditableGameBoard;
import model.board.Position;
import model.entities.EnergyPotion;
import model.entities.Wall;
import model.stats.StatRegistry;

/**
 * Remplit un plateau au hasard : d'abord les joueurs, puis les murs, puis les potions d'énergie,
 * chacun sur une case libre différente.
 *
 * Les joueurs sont obligatoires : s'il n'y a pas assez de cases libres pour tous,
 * une exception est levée et rien n'est posé.
 * Les murs et les potions sont posés dans la limite des cases restantes.
 */
public class RandomBoardGenerator implements BoardGenerator {

    private static final String NULL_BOARD_MESSAGE = "The board must not be null";
    private static final String NULL_PLAYERS_MESSAGE = "The players list must not be null";
    private static final String NULL_RANDOM_MESSAGE = "The random generator must not be null";
    private static final String NEGATIVE_WALLS_MESSAGE = "The wall count must not be negative";
    private static final String NEGATIVE_POTIONS_MESSAGE = "The potion count must not be negative";
    private static final String NOT_ENOUGH_CELLS_MESSAGE =
            "Not enough free cells on the board for all players";
    private static final String PLACEMENT_FAILED_MESSAGE =
            "The element could not be placed (already on the board?): ";

    private final List<BoardElement> players;
    private final int wallCount;
    private final int potionCount;
    private final Random random;

    /**
     * @param players     les joueurs à placer (déjà créés sur le plateau qui sera généré)
     * @param wallCount   le nombre de murs à placer
     * @param potionCount le nombre de potions d'énergie à placer
     * @param random      le générateur aléatoire (une graine fixe donne toujours le même plateau)
     */
    public RandomBoardGenerator(List<? extends BoardElement> players, int wallCount, int potionCount,
                                Random random) {
        Objects.requireNonNull(players, NULL_PLAYERS_MESSAGE);
        Objects.requireNonNull(random, NULL_RANDOM_MESSAGE);

        if (wallCount < 0) {
            throw new IllegalArgumentException(NEGATIVE_WALLS_MESSAGE);
        }
        if (potionCount < 0) {
            throw new IllegalArgumentException(NEGATIVE_POTIONS_MESSAGE);
        }

        // List.copyOf refuse aussi les joueurs null
        this.players = List.copyOf(players);
        this.wallCount = wallCount;
        this.potionCount = potionCount;
        this.random = random;
    }

    @Override
    /**
     * Génère le contenu du plateau.
     * @param board le plateau sur lequel l'action est réalisée
     */
    public void generate(EditableGameBoard board) {
        Objects.requireNonNull(board, NULL_BOARD_MESSAGE);

        List<Position> freePositions = getFreePositions(board);

        // vérification avant de poser quoi que ce soit : le plateau n'est jamais laissé à moitié rempli
        if (players.size() > freePositions.size()) {
            throw new IllegalStateException(NOT_ENOUGH_CELLS_MESSAGE);
        }

        Collections.shuffle(freePositions, random);
        Iterator<Position> cells = freePositions.iterator();

        // 1. joueurs (il y a forcément assez de cases, vérifié plus haut)
        for (BoardElement player : players) {
            place(board, player, cells.next());
        }

        // 2. murs, dans la limite des cases restantes
        for (int i = 0; i < wallCount && cells.hasNext(); i++) {
            place(board, new Wall(), cells.next());
        }

        // 3. potions neutres (visibles par tous), dans la limite des cases restantes
        for (int i = 0; i < potionCount && cells.hasNext(); i++) {
            place(board, EnergyPotion.createEnergyPotion(StatRegistry.MAIN_REGISTRY, board), cells.next());
        }
    }

    private void place(EditableGameBoard board, BoardElement element, Position pos) {
        if (!board.addElementAt(element, pos)) {
            throw new IllegalStateException(PLACEMENT_FAILED_MESSAGE + element);
        }
    }

    private List<Position> getFreePositions(EditableGameBoard board) {
        List<Position> free = new ArrayList<>();

        // i = ligne, j = colonne
        for (int i = 0; i < board.getRowSize(); i++) {
            for (int j = 0; j < board.getColumnSize(); j++) {
                Position pos = new Position(i, j);

                if (board.getElementAt(pos) == null) {
                    free.add(pos);
                }
            }
        }
        return free;
    }
}
