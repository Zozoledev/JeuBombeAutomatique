package model.entities;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import model.board.BoardElement;
import model.board.EditableGameBoard;
import model.board.Position;
import model.gameactions.GameAction;
import model.gameactions.HealAction;
import model.stats.StatRegistry;
import model.stats.Variable;

/**
 * Potion d'énergie : soigne celui qui prend sa place quand elle est supprimée du plateau
 * (par exemple quand un joueur marche dessus).
 */
public class EnergyPotion extends AbstractEventEntity {

    private static final String NULL_REGISTRY_MESSAGE =
            "The stat registry must not be null";
    private static final String NULL_BOARD_MESSAGE =
            "The master board must not be null";

    // stats d'une potion, initialisées avec leur valeur par défaut du registre
    private static final List<Variable> POTION_STATS = List.of(
            Variable.HEALAMOUNT
    );

    private EnergyPotion(Map<Integer, Integer> stats, Set<BoardElement> owners, EditableGameBoard masterBoard) {
        super(stats, owners, masterBoard);
    }

    /**
     * Crée l'objet demandé par cette partie du modèle.
     * @param registry le registre des statistiques
     * @param masterBoard le plateau principal
     * @param owners les acteurs autorisés à voir l'entité
     */
    public static EnergyPotion createEnergyPotion(StatRegistry registry, EditableGameBoard masterBoard, Set<BoardElement> owners) {

        Objects.requireNonNull(registry, NULL_REGISTRY_MESSAGE);
        Objects.requireNonNull(masterBoard, NULL_BOARD_MESSAGE);

        EnergyPotion potion = new EnergyPotion(initStats(registry, POTION_STATS), owners, masterBoard);
        potion.startListening();

        return potion;
    }

    // création de potion neutre sur la carte
    /**
     * Crée l'objet demandé par cette partie du modèle.
     * @param registry le registre des statistiques
     * @param masterBoard le plateau principal
     */
    public static EnergyPotion createEnergyPotion(StatRegistry registry, EditableGameBoard masterBoard) {
        return createEnergyPotion(registry, masterBoard, null);
    }

    /** Soin de celui qui est sur la case de la potion. */
    @Override
    /**
     * Crée l'action produite lors de l'interaction.
     * @param pos la position concernée
     */
    protected GameAction createInteraction(Position pos) {
        return new HealAction(this, pos, 0, 0, getBoard());
    }

    @Override
    /**
     * Indique si une entité peut traverser cette case.
     */
    public boolean isPassable() {
        return true;
    }
}
