package model.generators;

import java.util.Iterator;
import java.util.List;
import java.util.Objects;

import model.board.BoardElement;
import model.board.BoardGenerator;
import model.board.EditableGameBoard;
import model.board.Position;
import model.entities.EnergyPotion;
import model.entities.Wall;
import model.stats.StatRegistry;

/**
 * Génère toujours le même plateau initial, décrit par un niveau sous forme de texte :
 * une chaîne par ligne (i), un caractère par colonne (j).
 *
 * <pre>
 *   P  emplacement de joueur (les joueurs sont posés dans l'ordre de lecture : ligne par ligne, de gauche à droite)
 *   #  mur
 *   +  potion d'énergie (visible par tous)
 *   .  case vide
 * </pre>
 *
 * Il peut y avoir moins de joueurs que d'emplacements P : les emplacements en trop restent vides.
 */
public class FixedBoardGenerator implements BoardGenerator {

    /** Valeur publique utilisée par le modèle : PLAYER. */
    public static final char PLAYER = 'P';
    /** Valeur publique utilisée par le modèle : WALL. */
    public static final char WALL = '#';
    /** Valeur publique utilisée par le modèle : POTION. */
    public static final char POTION = '+';
    /** Valeur publique utilisée par le modèle : EMPTY. */
    public static final char EMPTY = '.';

    /** Niveau par défaut : 8 lignes x 10 colonnes, symétrique, un joueur dans chaque coin. */
    public static final List<String> DEFAULT_LEVEL = List.of(
            "P........P",
            "..#....#..",
            "..#.++.#..",
            "....##....",
            "....##....",
            "..#.++.#..",
            "..#....#..",
            "P........P"
    );

    private static final String NULL_BOARD_MESSAGE = "The board must not be null";
    private static final String NULL_PLAYERS_MESSAGE = "The players list must not be null";
    private static final String NULL_LEVEL_MESSAGE = "The level must not be null";
    private static final String EMPTY_LEVEL_MESSAGE = "The level must have at least one row and one column";
    private static final String RAGGED_LEVEL_MESSAGE = "All the rows of the level must have the same length";
    private static final String UNKNOWN_CHAR_MESSAGE = "Unknown character in the level: ";
    private static final String TOO_MANY_PLAYERS_MESSAGE = "More players than player spots in the level: ";
    private static final String WRONG_SIZE_MESSAGE = "The board size does not match the level size: ";
    private static final String CELL_NOT_EMPTY_MESSAGE = "The board cell is not empty: ";
    private static final String PLACEMENT_FAILED_MESSAGE =
            "The element could not be placed (already on the board?): ";

    private final List<BoardElement> players;
    private final List<String> level;

    /**
     * Utilise le niveau par défaut (DEFAULT_LEVEL).
     *
     * @param players les joueurs à placer (déjà créés sur le plateau qui sera généré)
     */
    public FixedBoardGenerator(List<? extends BoardElement> players) {
        this(players, DEFAULT_LEVEL);
    }

    /**
     * @param players les joueurs à placer (déjà créés sur le plateau qui sera généré)
     * @param level   le niveau : une chaîne par ligne, toutes de la même longueur
     */
    public FixedBoardGenerator(List<? extends BoardElement> players, List<String> level) {
        Objects.requireNonNull(players, NULL_PLAYERS_MESSAGE);
        Objects.requireNonNull(level, NULL_LEVEL_MESSAGE);

        // List.copyOf refuse aussi les éléments null
        this.players = List.copyOf(players);
        this.level = List.copyOf(level);

        checkLevel();
    }

    /** @return le nombre de lignes du niveau (pour créer un plateau de la bonne taille) */
    public int getRowCount() {
        return level.size();
    }

    /** @return le nombre de colonnes du niveau (pour créer un plateau de la bonne taille) */
    public int getColumnCount() {
        return level.get(0).length();
    }

    @Override
    /**
     * Génère le contenu du plateau.
     * @param board le plateau sur lequel l'action est réalisée
     */
    public void generate(EditableGameBoard board) {
        Objects.requireNonNull(board, NULL_BOARD_MESSAGE);

        if (board.getRowSize() != getRowCount() || board.getColumnSize() != getColumnCount()) {
            throw new IllegalArgumentException(WRONG_SIZE_MESSAGE
                    + board.getRowSize() + "x" + board.getColumnSize()
                    + " instead of " + getRowCount() + "x" + getColumnCount());
        }

        // vérification avant de poser quoi que ce soit : le plateau n'est jamais laissé à moitié rempli
        // (addElementAt remplace l'occupant d'une case, on ne veut rien écraser)
        for (int i = 0; i < getRowCount(); i++) {
            for (int j = 0; j < getColumnCount(); j++) {
                Position pos = new Position(i, j);

                if (charAt(pos) != EMPTY && board.getElementAt(pos) != null) {
                    throw new IllegalStateException(CELL_NOT_EMPTY_MESSAGE + pos);
                }
            }
        }

        Iterator<BoardElement> nextPlayer = players.iterator();

        for (int i = 0; i < getRowCount(); i++) {
            for (int j = 0; j < getColumnCount(); j++) {
                Position pos = new Position(i, j);

                switch (charAt(pos)) {
                    case PLAYER:
                        if (nextPlayer.hasNext()) {
                            place(board, nextPlayer.next(), pos);
                        }
                        break;
                    case WALL:
                        place(board, new Wall(), pos);
                        break;
                    case POTION:
                        place(board, EnergyPotion.createEnergyPotion(StatRegistry.MAIN_REGISTRY, board), pos);
                        break;
                    default:
                        // EMPTY : rien à poser
                        break;
                }
            }
        }
    }

    private char charAt(Position pos) {
        return level.get(pos.getI()).charAt(pos.getJ());
    }

    private void place(EditableGameBoard board, BoardElement element, Position pos) {
        if (!board.addElementAt(element, pos)) {
            throw new IllegalStateException(PLACEMENT_FAILED_MESSAGE + element);
        }
    }

    /** Vérifie que le niveau est rectangulaire, ne contient que des caractères connus et assez de places. */
    private void checkLevel() {
        if (level.isEmpty() || level.get(0).isEmpty()) {
            throw new IllegalArgumentException(EMPTY_LEVEL_MESSAGE);
        }

        int columns = level.get(0).length();
        int playerSpots = 0;

        for (String row : level) {
            if (row.length() != columns) {
                throw new IllegalArgumentException(RAGGED_LEVEL_MESSAGE);
            }

            for (char c : row.toCharArray()) {
                if (c != PLAYER && c != WALL && c != POTION && c != EMPTY) {
                    throw new IllegalArgumentException(UNKNOWN_CHAR_MESSAGE + "'" + c + "'");
                }
                if (c == PLAYER) {
                    playerSpots++;
                }
            }
        }

        if (players.size() > playerSpots) {
            throw new IllegalArgumentException(TOO_MANY_PLAYERS_MESSAGE
                    + players.size() + " > " + playerSpots);
        }
    }
}
