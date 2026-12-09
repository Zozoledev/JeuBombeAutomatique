package model.observer;

import util.observer.*;

/** Définit le contrat utilisé par le modèle du jeu. */
public interface MatrixListener extends ModelListener {
    /**
     * Réagit à l'ajout d'un élément dans la matrice.
     * @param e l'élément concerné
     */
    public void addedElement(Object e);
    /**
     * Réagit au retrait d'un élément de la matrice.
     * @param e l'élément concerné
     * @param i la ligne
     * @param j la colonne
     */
    public void removedElement(Object e, int i, int j);
}
