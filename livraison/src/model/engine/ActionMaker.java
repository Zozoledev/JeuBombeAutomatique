package model.engine;

import java.util.Map;

import model.actionfactories.ActionKey;
import model.gameactions.GameAction;

/** Définit le contrat utilisé par le modèle du jeu. */
public interface ActionMaker {

    void makeAction();

    Map<ActionKey, GameAction> getAvailableActions();
}
