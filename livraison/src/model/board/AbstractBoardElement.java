package model.board;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import util.observer.AbstractListanableModel;

/** Représente un élément du modèle du jeu. */
public abstract class AbstractBoardElement extends AbstractListanableModel
        implements BoardElement {

    private final Set<BoardElement> owners;

    /**
     * Construit l’élément correspondant.
     */
    protected AbstractBoardElement() {

        this(null);
    }

    /**
     * @param owners les éléments qui peuvent voir cet élément, ou null s'il est visible par tous
     */
    protected AbstractBoardElement(Set<BoardElement> owners) {

        this.owners = owners == null
                ? null
                : Collections.unmodifiableSet(new HashSet<>(owners));
    }

    @Override
    /**
     * Retourne les acteurs autorisés à voir cet élément.
     */
    public Set<BoardElement> getOwners() {
        return owners;
    }
}