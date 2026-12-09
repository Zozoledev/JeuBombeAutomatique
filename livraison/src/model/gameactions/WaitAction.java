package model.gameactions;

/** Représente un élément du modèle du jeu. */
public class WaitAction implements GameAction{

    /**
     * Construit l’élément correspondant.
     */
    public WaitAction(){

    }
    @Override
    /**
     * Indique si l'action peut être réalisée dans son état actuel.
     */
    public boolean isValid(){

        return true;
    }
    @Override
    /**
     * Exécute l'action.
     */
    public void execute(){

    }
}
