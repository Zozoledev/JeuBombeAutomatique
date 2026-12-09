package model.observer;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import util.observer.AbstractListanableModel;
import util.observer.ModelListener;

/** Représente un élément du modèle du jeu. */
public abstract class AbstractListanableMatrix extends AbstractListanableModel implements ListanableMatrix {

    private static final String NULL_LISTENER_MESSAGE = "The listener must not be null";

    private final List<MatrixListener> matrixListeners = new ArrayList<>();

    @Override
    /**
     * Ajoute un observateur de la matrice.
     * @param ml l'observateur à retirer
     */
    public void addListener(MatrixListener ml) {

        Objects.requireNonNull(ml, NULL_LISTENER_MESSAGE);

        super.addListener(ml);
        matrixListeners.add(ml);
    }

    @Override
    /**
     * Retire un observateur de la matrice.
     * @param l l'observateur à retirer
     */
    public void removeListener(ModelListener l) {


        super.removeListener(l);
        matrixListeners.remove(l);
    }

    // les boucles parcourent une copie : un écouteur peut se désabonner pendant la notification
    // (ex. une mine qui explose quand elle est supprimée)
    /**
     * Construit l’élément correspondant.
     * @param e l'élément concerné
     */
    protected void fireAddedElement(Object e) {

        for (MatrixListener ml : new ArrayList<>(matrixListeners)) {

            ml.addedElement(e);
        }

        fireChangement();
    }

    /**
     * Construit l’élément correspondant.
     * @param e l'élément concerné
     * @param i la ligne
     * @param j la colonne
     */
    protected void fireRemoveElement(Object e, int i, int j) {

        for (MatrixListener ml : new ArrayList<>(matrixListeners)) {

            ml.removedElement(e, i, j);
        }

        fireChangement();
    }
}


