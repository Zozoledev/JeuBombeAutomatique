package model.entities;

import java.util.Map;
import java.util.Objects;
import java.util.Set;

import model.board.BoardElement;
import model.board.EditableGameBoard;
import model.board.Position;
import model.engine.EventElement;
import model.gameactions.GameAction;

/**
 * Entité qui fait une seule action quand elle est supprimée du plateau, puis disparaît (mine, potion...).
 *
 * Elle écoute le plateau : quand le plateau annonce sa suppression (par exemple parce qu'un joueur
 * a marché sur sa case), elle retient la case (i, j) où elle était, arrête d'écouter le plateau,
 * puis appelle onInteractionDo().
 *
 * L'action est créée à ce moment-là (createInteraction), car c'est seulement là qu'on connaît la case :
 * l'entité n'est déjà plus sur le plateau.
 */
public abstract class AbstractEventEntity extends AbstractEntity implements EventElement {

    private static final String NULL_BOARD_MESSAGE = "The board must not be null";

    private final EditableGameBoard board;

    /** Case où l'entité a été supprimée, null tant qu'elle ne l'a pas été. */
    private Position removedAt;

    /**
     * @param stats  les stats de l'entité
     * @param owners les éléments qui voient l'entité, ou null si elle est visible par tous
     * @param board  le plateau à écouter
     */
    protected AbstractEventEntity(Map<Integer, Integer> stats, Set<BoardElement> owners,
                                  EditableGameBoard board) {
        super(stats, owners);
        this.board = Objects.requireNonNull(board, NULL_BOARD_MESSAGE);
    }

    /** À appeler une fois l'entité créée (pas dans le constructeur, pour ne pas publier this trop tôt). */
    protected void startListening() {
        board.addListener(this);
    }

    /**
     * Retourne la valeur associée à cette partie du modèle.
     */
    protected EditableGameBoard getBoard() {
        return board;
    }

    /**
     * Crée l'action à faire quand l'entité est supprimée.
     *
     * @param pos la case où l'entité était
     * @return l'action à exécuter
     */
    protected abstract GameAction createInteraction(Position pos);

    /** Exécute l'action de l'entité sur la case où elle a été supprimée. */
    @Override
    /**
     * Exécute l'action liée à l'interaction sur la case concernée.
     */
    public void onInteractionDo() {
        if (removedAt == null) {
            return;
        }

        GameAction interaction = createInteraction(new Position(removedAt));

        if (interaction != null && interaction.isValid()) {
            interaction.execute();
        }
    }

    @Override
    /**
     * Réagit au retrait d'un élément de la matrice.
     * @param e l'élément concerné
     * @param i la ligne
     * @param j la colonne
     */
    public void removedElement(Object e, int i, int j) {
        if (e != this || removedAt != null) {
            return;
        }

        removedAt = new Position(i, j);

        // une seule fois : l'entité n'est plus sur le plateau, elle n'a plus besoin de l'écouter
        board.removeListener(this);

        onInteractionDo();
    }

    @Override
    /**
     * Réagit à l'ajout d'un élément dans la matrice.
     * @param e l'élément concerné
     */
    public void addedElement(Object e) {
        // rien à faire : seule la suppression déclenche l'entité
    }

    @Override
    /**
     * Réagit à une modification du modèle observé.
     * @param source la source ayant modifié le modèle
     */
    public void modelUpdate(Object source) {
        // rien à faire : le plateau notifie aussi ses changements généraux, ils ne déclenchent rien
    }
}
