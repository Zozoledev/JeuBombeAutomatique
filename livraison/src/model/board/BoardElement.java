package model.board;

import java.util.Set;

import util.observer.ListanableModel;

/** Définit le contrat utilisé par le modèle du jeu. */
public interface BoardElement extends ListanableModel {

    boolean isPassable();

    Set<BoardElement> getOwners();
}