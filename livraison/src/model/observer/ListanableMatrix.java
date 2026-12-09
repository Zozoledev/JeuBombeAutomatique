package model.observer;

import util.observer.*;

/** Définit le contrat utilisé par le modèle du jeu. */
public interface ListanableMatrix extends ListanableModel {
    /**
     * Ajoute un observateur de la matrice.
     * @param ml l'observateur à retirer
     */
    public void addListener(MatrixListener ml);


}
