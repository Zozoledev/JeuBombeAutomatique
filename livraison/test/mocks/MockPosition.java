package mocks;

import java.util.Objects;

import model.board.Position;

/**
 * Mock d'une position : coordonnées constantes,
 * les setters passent à d'autres constantes sans utiliser leur paramètre.
 *
 * new MockPosition() donne la position de départ (START_I, START_J) ;
 * les méthodes statiques donnent d'autres positions constantes, chacune avec un nom.
 */
public class MockPosition extends Position {

    public static final int START_I = 1;
    public static final int START_J = 2;
    public static final int CHANGED_I = 3;
    public static final int CHANGED_J = 0;

    private int i = START_I;
    private int j = START_J;

    public MockPosition() {
        super(0, 0); // obligatoire, Position n'a pas de constructeur vide
    }

    private MockPosition(int i, int j) {
        this();
        this.i = i;
        this.j = j;
    }

    /** @return (0, 0) */
    public static MockPosition origin() {
        return new MockPosition(0, 0);
    }

    /** @return (0, 1) */
    public static MockPosition rightOfOrigin() {
        return new MockPosition(0, 1);
    }

    /** @return (1, 0) */
    public static MockPosition belowOrigin() {
        return new MockPosition(1, 0);
    }

    /** @return (3, 3) */
    public static MockPosition far() {
        return new MockPosition(3, 3);
    }

    /** @return (5, 0) : hors des plateaux utilisés dans les tests (5 lignes au plus) */
    public static MockPosition outOfBoard() {
        return new MockPosition(5, 0);
    }

    /** @return (0, -1) : colonne négative */
    public static MockPosition negative() {
        return new MockPosition(0, -1);
    }

    @Override
    public int getI() {
        return i;
    }

    @Override
    public int getJ() {
        return j;
    }

    @Override
    public void setI(int ignored) {
        i = CHANGED_I;
    }

    @Override
    public void setJ(int ignored) {
        j = CHANGED_J;
    }

    // les plateaux rangent les positions dans une HashMap
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Position)) {
            return false;
        }
        Position other = (Position) o;
        return i == other.getI() && j == other.getJ();
    }

    @Override
    public int hashCode() {
        return Objects.hash(i, j);
    }
}
