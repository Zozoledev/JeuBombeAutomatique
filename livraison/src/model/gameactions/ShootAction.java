package model.gameactions;

import model.board.BoardElement;
import model.board.EditableGameBoard;
import model.board.Position;
import model.stats.StatHolder;

/** Représente un élément du modèle du jeu. */
public class ShootAction implements GameAction {
    private String direction; //Direction
    private int range;
    private StatHolder shooter;
    private final EditableGameBoard board;

    /**
     * Construit l’élément correspondant.
     * @param direction la direction de l'action
     * @param range la portée du tir
     * @param shooter l'acteur qui tire
     * @param board le plateau sur lequel l'action est réalisée
     */
    public ShootAction(String direction, int range, StatHolder shooter,EditableGameBoard board) {
        this.direction = direction;
        this.range = range;
        this.shooter = shooter;
        this.board=board;
    }
    /**
     * Retourne la direction de l'action.
     */
    public String getDirection() {
        return direction;
    }
    /**
     * Retourne la portée de l'action.
     */
    public int getRange() {
        return range;
    }
    /**
     * Retourne l'acteur à l'origine du tir.
     */
    public StatHolder getShooter() {
        return shooter;
    }

    @Override
    /**
     * Indique si l'action peut être réalisée dans son état actuel.
     */
    public boolean isValid(){
        return shooter != null
                && board != null
                && direction != null
                && range > 0
                && board.getPositionOf((BoardElement) shooter) != null;
    }
    @Override
    /**
     * Exécute l'action.
     */
    public void execute(){
        if (isValid()){

            //temporaire
            // i = ligne, j = colonne (même convention que Position, Direction et DoubleMapBoard)
            int di = 0;
            int dj = 0;
            switch (direction.toUpperCase()) {
                case "UP":
                    di = -1;
                    break;
                case "DOWN":
                    di = 1;
                    break;
                case "LEFT":
                    dj = -1;
                    break;
                case "RIGHT":
                    dj = 1;
                    break;
                default:
                    return;
            }



            Position current = board.getPositionOf((BoardElement) shooter);
            int i = current.getI();
            int j = current.getJ();
            //ajoute en i ou j, ce qui donne jusqu'où va la fleche
            for (int step = 1; step <= range; step++) {
                i += di;
                j += dj;

                // regarde si on est dans le tableau avec cette position
                if (i < 0 || i >= board.getRowSize() || j < 0 || j >= board.getColumnSize()) {
                    break;
                }

                Position targetPos = new Position(i, j);
                BoardElement target = board.getElementAt(targetPos);

                if (target != null) {
                    // Si l'élément bloque le passage (mur, joueur, bombe, etc.) je suppose que je dois enlever cette condition ? comme dans placeAction
                    if (!target.isPassable()) {
                        // S'il a des stats (joueur, mur destructible, etc.), on inflige les dégâts
                        if (target instanceof StatHolder) {
                            GameAction damage = new DamageAction(shooter, i - current.getI(), j - current.getJ(), board);
                            if (damage.isValid()) {
                                damage.execute();
                            }
                        }
                        // La flèche est arrêtée par l'obstacle dans tous les cas
                        break;
                    }
                }
            }
        }
    }
}
