package model.engine;

import model.observer.MatrixListener;

/** Définit le contrat utilisé par le modèle du jeu. */
public interface EventElement extends MatrixListener {

    void onInteractionDo();
}