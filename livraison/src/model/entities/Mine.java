package model.entities;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import model.board.BoardElement;
import model.board.EditableGameBoard;
import model.board.Position;
import model.gameactions.DamageAction;
import model.gameactions.GameAction;
import model.stats.StatRegistry;
import model.stats.Variable;

/**
 * Mine : quand elle est supprimée du plateau parce qu'un joueur a marché dessus,
 * elle inflige ses dégâts (DAMAGE) à ce joueur seulement.
 */
public class Mine extends AbstractEventEntity {

    private static final String NULL_REGISTRY_MESSAGE =
            "The stat registry must not be null";
    private static final String NULL_BOARD_MESSAGE =
            "The master board must not be null";

    // stats d'une mine, initialisées avec leur valeur par défaut du registre
    private static final List<Variable> MINE_STATS = List.of(
            Variable.DAMAGE
    );

    private Mine(Map<Integer, Integer> stats, Set<BoardElement> owners, EditableGameBoard masterBoard) {
        super(stats, owners, masterBoard);
    }

    /**
     * Crée l'objet demandé par cette partie du modèle.
     * @param registry le registre des statistiques
     * @param masterBoard le plateau principal
     * @param owners les acteurs autorisés à voir l'entité
     */
    public static Mine createMine(StatRegistry registry, EditableGameBoard masterBoard,
                                  Set<BoardElement> owners) {

        Objects.requireNonNull(registry, NULL_REGISTRY_MESSAGE);
        Objects.requireNonNull(masterBoard, NULL_BOARD_MESSAGE);

        Mine mine = new Mine(initStats(registry, MINE_STATS), owners, masterBoard);
        mine.startListening();

        return mine;
    }

    /** Dégâts uniquement sur la case de la mine, c'est-à-dire sur celui qui a marché dessus. */
    @Override
    /**
     * Crée l'action produite lors de l'interaction.
     * @param pos la position concernée
     */
    protected GameAction createInteraction(Position pos) {
        return new DamageAction(this, pos, 0, 0, getBoard());
    }

    @Override
    /**
     * Indique si une entité peut traverser cette case.
     */
    public boolean isPassable() {
        return true;
    }
}
