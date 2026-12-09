package model.gameactions;

/** Définit le contrat utilisé par le modèle du jeu. */
public interface GameAction {

    boolean isValid();

    void execute();
}
