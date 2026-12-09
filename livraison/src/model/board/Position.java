package model.board;

import java.util.Objects;

/**
 * Case du plateau : i = ligne, j = colonne.
 */
public class Position {

    private int i;
    private int j;

    /**
     * @param i la ligne
     * @param j la colonne
     */
    public Position(int i, int j) {

        this.i = i;
        this.j = j;
    }

    /**
     * Construit l’élément correspondant.
     * @param pos la position concernée
     */
    public Position(Position pos) {

        this(pos.getI(), pos.getJ());
    }

    /** @return la ligne */
    public int getI() {
        return i;
    }

    /** @return la colonne */
    public int getJ() {
        return j;
    }

    /**
     * Déplace la position vers la ligne indiquée.
     * @param i la ligne
     */
    public void setI(int i) {
        this.i = i;
    }

    /**
     * Déplace la position vers la colonne indiquée.
     * @param j la colonne
     */
    public void setJ(int j) {
        this.j = j;
    }

    @Override
    /**
     * Compare cette position avec un autre objet.
     * @param o le paramètre utilisé pour cette opération
     */
    public boolean equals(Object o) {

        if (this == o) {

            return true;
        }

        if (!(o instanceof Position)) {

            return false;
        }

        Position other = (Position) o;
        return i == other.i && j == other.j;
    }

    @Override
    /**
     * Retourne le code de hachage associé à la position.
     */
    public int hashCode() {
        return Objects.hash(i, j);
    }

    @Override
    /**
     * Fournit une représentation lisible de la position.
     */
    public String toString() {
        return "(" + i + ", " + j + ")";
    }
}
