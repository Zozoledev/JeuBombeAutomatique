package model.orders;

import java.util.*;

/**
 * Représente une partie générique du modèle du jeu.
 * @param <T> le type des éléments manipulés
 */
public class FixedOrder<T> extends AbstractOrderMaker<T> {

    /**
     * Construit l’élément correspondant.
     * @param list la liste d'éléments constituant l'ordre
     */
    public FixedOrder(List<T> list) {

        super(list);
    }

    @Override
    /**
     * Réinitialise l'ordre de parcours.
     */
    public void reset() {

        current = 0;
        this.addAllFromAdded();
    }
}