package model.entities;

import model.board.AbstractBoardElement;

/** Représente un élément du modèle du jeu. */
public class Wall extends AbstractBoardElement {

    /**
     * Construit l’élément correspondant.
     */
    public Wall() {

        super();
    }

    @Override
    /**
     * Indique si une entité peut traverser cette case.
     */
    public boolean isPassable() {
        return false;
    }
}