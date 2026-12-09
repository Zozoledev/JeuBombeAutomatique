package model.gameactions;

import model.board.BoardElement;
import model.board.EditableGameBoard;
import model.board.Position;

import model.stats.StatHolder;
import model.stats.Variable;

/**
 * Inflige des dégâts à l'élément situé à la case (di, dj) relative à l'attaquant :
 * la cible perd DAMAGE (stat de l'attaquant) points d'énergie, et meurt si elle tombe à 0.
 * La cible est cherchée au moment de l'exécution.
 */
public class DamageAction implements GameAction {

    private final StatHolder damager;
    /** Case de départ fixe, ou null pour utiliser la case actuelle de l'attaquant. */
    private final Position origin;
    private final int di;
    private final int dj;
    private final EditableGameBoard masterBoard;

    /** La case de départ est la case actuelle de l'attaquant sur le plateau. */
    public DamageAction(StatHolder damager, int di, int dj, EditableGameBoard masterBoard) {
        this(damager, null, di, dj, masterBoard);
    }

    /**
     * @param origin la case de départ de (di, dj), utile si l'attaquant n'est plus sur le plateau
     *               (mine qui explose quand elle est supprimée) ; null = case actuelle de l'attaquant
     */
    public DamageAction(StatHolder damager, Position origin, int di, int dj, EditableGameBoard masterBoard) {
        this.damager = damager;
        this.origin = origin == null ? null : new Position(origin);
        this.di = di;
        this.dj = dj;
        this.masterBoard = masterBoard;
    }

    private Position getTargetPosition() {

        Position origin = this.origin != null
                ? this.origin
                : masterBoard.getPositionOf((BoardElement) damager);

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

        if (damager == null || masterBoard == null || !(damager instanceof BoardElement)) {
            return false;
        }

        if (damager.getStat(Variable.DAMAGE.ordinal()) <= 0) {
            return false;
        }

        Position target = getTargetPosition();

        if (target == null) {
            return false;
        }

        // seules les cibles qui ont de l'énergie peuvent subir des dégâts
        BoardElement damaged = masterBoard.getElementAt(target);

        return damaged instanceof StatHolder
                && ((StatHolder) damaged).hasStat(Variable.ENERGY.ordinal());
    }

    @Override
    /**
     * Exécute l'action.
     */
    public void execute() {

        if (isValid()) {

            BoardElement target = masterBoard.getElementAt(getTargetPosition());
            StatHolder damaged = (StatHolder) target;

            // bouclier actif : les dégâts sont absorbés
            if (damaged.hasStat(Variable.SHIELDED.ordinal())
                    && damaged.getStat(Variable.SHIELDED.ordinal()) > 0) {
                return;
            }

            damaged.modifyStat(Variable.ENERGY.ordinal(), -damager.getStat(Variable.DAMAGE.ordinal()));

            if (damaged.getStat(Variable.ENERGY.ordinal()) <= 0) {

                GameAction dieAction = new DieAction(masterBoard, target);

                if (dieAction.isValid()) {
                    dieAction.execute();
                }
            }
        }
    }
}
