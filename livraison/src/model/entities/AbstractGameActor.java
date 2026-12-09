package model.entities;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import model.actionfactories.ActionKey;
import model.board.BoardElement;
import model.board.EditableGameBoard;
import model.board.GameBoard;
import model.board.ProxyGameBoard;
import model.engine.ActionMaker;
import model.gameactions.GameAction;
import model.session.ProxyHolder;
import model.stats.Variable;

/** Représente un élément du modèle du jeu. */
public abstract class AbstractGameActor extends AbstractEntity 
    implements ActionMaker, ProxyHolder {

    private static final String NULL_PROVIDER_MESSAGE =
            "The action provider must not be null";
    private static final String NULL_BOARD_MESSAGE =
            "The board must not be null";
    private static final String NULL_TYPE_MESSAGE =
            "The action type must not be null";
    private static final String NULL_ACTION_MESSAGE =
            "The action must not be null";

    private final ActionProvider actionProvider;
    private final Map<ActionKey, GameAction> possibleActions = new HashMap<>();
    private GameBoard proxy;

    /**
     * Construit l’élément correspondant.
     * @param stats les statistiques initiales de l'entité
     * @param owners les acteurs autorisés à voir l'entité
     * @param actionProvider le fournisseur d'actions de l'acteur
     */
    protected AbstractGameActor(Map<Integer, Integer> stats, Set<BoardElement> owners, ActionProvider actionProvider) {
        super(stats, owners);
        Objects.requireNonNull(actionProvider, NULL_PROVIDER_MESSAGE);
        this.actionProvider = actionProvider;
    }

    /**
     * Associe le plateau modifiable utilisé par l'acteur.
     * @param board le plateau sur lequel l'action est réalisée
     */
    public void setBoard(EditableGameBoard board) {
        Objects.requireNonNull(board, NULL_BOARD_MESSAGE);
        this.proxy = new ProxyGameBoard(board, this);
    }

    @Override
    /**
     * Retourne la vue du plateau réservée à cet acteur.
     */
    public GameBoard getProxy() {
        return proxy;
    }

    /**
     * Ajoute une action disponible sous la clé indiquée.
     * @param id l'identifiant de la statistique
     * @param action l'action à exécuter
     */
    public void addAvailableAction(ActionKey id, GameAction action) {
        Objects.requireNonNull(id, NULL_TYPE_MESSAGE);
        Objects.requireNonNull(action, NULL_ACTION_MESSAGE);

        possibleActions.put(id, action);
    }

    @Override
    /**
     * Retourne les actions disponibles pour cet acteur.
     */
    public Map<ActionKey, GameAction> getAvailableActions() {
        return Collections.unmodifiableMap(possibleActions);
    }

    @Override
    /**
     * Choisit et effectue la prochaine action de l'acteur.
     */
    public void makeAction() {
        if (proxy == null) {
            return;
        }

        // le bouclier activé au tour précédent expire au début de ce tour
        dropShield();

        GameAction chosenAction = actionProvider.getNextAction(this, proxy);

        if (chosenAction != null && chosenAction.isValid()) {
            chosenAction.execute();
        }
    }

    private void dropShield() {
        int shielded = Variable.SHIELDED.ordinal();

        if (hasStat(shielded) && getStat(shielded) > 0) {
            modifyStat(shielded, -getStat(shielded));
        }
    }
}