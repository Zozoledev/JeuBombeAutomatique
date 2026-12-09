package model.actionfactories;

import java.util.List;

/**
 * Direction d'une action, avec son déplacement (di = ligne, dj = colonne),
 * même convention que Position et DoubleMapBoard : i = ligne, j = colonne.
 * NONE sert pour les actions sans direction (WAIT, EXPLODE, SHIELD...).
 */
public enum Direction {

    NONE(0, 0),
    UP(-1, 0),
    DOWN(1, 0),
    LEFT(0, -1),
    RIGHT(0, 1),
    UP_LEFT(-1, -1),
    UP_RIGHT(-1, 1),
    DOWN_LEFT(1, -1),
    DOWN_RIGHT(1, 1);

    /** Les 4 directions haut / bas / gauche / droite. */
    public static final List<Direction> CARDINALS = List.of(UP, DOWN, LEFT, RIGHT);

    /** Les 8 cases autour. */
    public static final List<Direction> AROUND =
            List.of(UP, DOWN, LEFT, RIGHT, UP_LEFT, UP_RIGHT, DOWN_LEFT, DOWN_RIGHT);

    /** Pour les actions sans direction. */
    public static final List<Direction> ONLY_NONE = List.of(NONE);

    private final int di;
    private final int dj;

    Direction(int di, int dj) {
        this.di = di;
        this.dj = dj;
    }

    /**
     * Retourne le déplacement vertical de l'action.
     */
    public int getDi() {
        return di;
    }

    /**
     * Retourne le déplacement horizontal de l'action.
     */
    public int getDj() {
        return dj;
    }
}
