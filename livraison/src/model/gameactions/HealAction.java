package model.gameactions;

import model.board.BoardElement;
import model.board.EditableGameBoard;
import model.board.Position;
import model.stats.StatHolder;
import model.stats.Variable;

/**
 * Soigne l'élément situé à la case (di, dj) relative au soigneur :
 * la cible gagne HEALAMOUNT (stat du soigneur) points d'énergie.
 */
public class HealAction implements GameAction {

    private final StatHolder healer;
    /** Case de départ fixe, ou null pour utiliser la case actuelle du soigneur. */
    private final Position origin;
    private final int di;
    private final int dj;
    private final EditableGameBoard masterBoard;

    /** La case de départ est la case actuelle du soigneur sur le plateau. */
    public HealAction(StatHolder healer, int di, int dj, EditableGameBoard masterBoard) {
        this(healer, null, di, dj, masterBoard);
    }

    /**
     * @param origin la case de départ de (di, dj), utile si le soigneur n'est plus sur le plateau
     *               (potion prise par un joueur) ; null = case actuelle du soigneur
     */
    public HealAction(StatHolder healer, Position origin, int di, int dj, EditableGameBoard masterBoard) {
        this.healer = healer;
        this.origin = origin == null ? null : new Position(origin);
        this.di = di;
        this.dj = dj;
        this.masterBoard = masterBoard;
    }

    private Position getTargetPosition() {

        Position origin = this.origin != null
                ? this.origin
                : masterBoard.getPositionOf((BoardElement) healer);

        if (origin == null) {
            return null;
        }

        int targetI = origin.getI() + di;
        int targetJ = origin.getJ() + dj;

        // i = ligne, j = colonne
        if (targetI < 0 || targetI >= masterBoard.getRowSize()
                || targetJ < 0 || targetJ >= masterBoard.getColumnSize()) {
            return null;
        }

        return new Position(targetI, targetJ);
    }

    @Override
    /**
     * Indique si l'action peut être réalisée dans son état actuel.
     */
    public boolean isValid() {

        if (healer == null || masterBoard == null || !(healer instanceof BoardElement)) {
            return false;
        }

        if (healer.getStat(Variable.HEALAMOUNT.ordinal()) <= 0) {
            return false;
        }

        Position target = getTargetPosition();

        if (target == null) {
            return false;
        }

        // seules les cibles qui ont de l'énergie peuvent être soignées
        BoardElement healed = masterBoard.getElementAt(target);

        return healed instanceof StatHolder
                && ((StatHolder) healed).hasStat(Variable.ENERGY.ordinal());
    }

    @Override
    /**
     * Exécute l'action.
     */
    public void execute() {

        if (isValid()) {

            StatHolder healed = (StatHolder) masterBoard.getElementAt(getTargetPosition());
            healed.modifyStat(Variable.ENERGY.ordinal(), healer.getStat(Variable.HEALAMOUNT.ordinal()));
        }
    }
}
