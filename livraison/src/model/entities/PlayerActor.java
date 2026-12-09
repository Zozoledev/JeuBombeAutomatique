package model.entities;


import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import model.actionfactories.ActionRegistry;
import model.actionfactories.ActionType;
import model.board.BoardElement;
import model.board.EditableGameBoard;
import model.stats.StatRegistry;
import model.stats.Variable;

/** Représente un élément du modèle du jeu. */
public class PlayerActor extends AbstractGameActor {

    private static final String NULL_REGISTRY_MESSAGE =
            "The stat registry must not be null";
    private static final String NULL_BOARD_MESSAGE =
            "The master board must not be null";
    private static final String NULL_PROVIDER_MESSAGE =
            "The action provider must not be null";

    // chaque type est créé dans toutes ses directions (ex. PLACE_MINE -> 8 actions)
    private static final List<ActionType> PLAYER_ACTIONS = List.of(
            ActionType.MOVE,
            ActionType.PLACE_MINE,
            ActionType.PLACE_BOMB,
            ActionType.PLACE_VISIBLE_MINE,
            ActionType.PLACE_VISIBLE_BOMB,
            ActionType.SHOOT,
            ActionType.SHIELD,
            ActionType.WAIT
    );

    // stats d'un joueur, initialisées avec leur valeur par défaut du registre
    private static final List<Variable> PLAYER_STATS = List.of(
            Variable.ENERGY,
            Variable.DAMAGE,
            Variable.ACTIONCOST,
            Variable.AMOUNTOFBOMBS,
            Variable.AMOUNTOFARROW,
            Variable.AMOUNTOFMINES,
            Variable.SHOOTRANGE,
            Variable.AMOUNTOFSHIELDS,
            Variable.SHIELDED
    );

    //pour ne pas instancier
    private PlayerActor(Map<Integer, Integer> stats, Set<BoardElement> owners,
                        ActionProvider actionProvider) {
        super(stats, owners, actionProvider);
    }

    /**
     * Crée l'objet demandé par cette partie du modèle.
     * @param registry le registre des statistiques
     * @param masterBoard le plateau principal
     * @param actionProvider le fournisseur d'actions de l'acteur
     * @param owners les acteurs autorisés à voir l'entité
     */
    public static PlayerActor createPlayer(StatRegistry registry, EditableGameBoard masterBoard,
                                           ActionProvider actionProvider, Set<BoardElement> owners) {

        Objects.requireNonNull(registry, NULL_REGISTRY_MESSAGE);
        Objects.requireNonNull(masterBoard, NULL_BOARD_MESSAGE);
        Objects.requireNonNull(actionProvider, NULL_PROVIDER_MESSAGE);

        PlayerActor player = new PlayerActor(initStats(registry, PLAYER_STATS), owners, actionProvider);
        player.setBoard(masterBoard);
        player.initActions(masterBoard);

        return player;
    }
    //joueur indé
    /**
     * Crée l'objet demandé par cette partie du modèle.
     * @param registry le registre des statistiques
     * @param masterBoard le plateau principal
     * @param actionProvider le fournisseur d'actions de l'acteur
     */
    public static PlayerActor createPlayer(StatRegistry registry, EditableGameBoard masterBoard,
                                           ActionProvider actionProvider) {
        return createPlayer(registry, masterBoard, actionProvider, null);
    }

    /**
     * Crée les actions du joueur à partir du registre principal.
     * Les poses de mines et de bombes n'y sont que si PlaceActions.registerAll(...) a été appelé avant :
     * sinon le joueur n'a simplement pas ces actions.
     */
    private void initActions(EditableGameBoard masterBoard) {
        for (ActionType type : PLAYER_ACTIONS) {
            ActionRegistry.MAIN_REGISTRY.createAll(type, masterBoard, this)
                    .forEach(this::addAvailableAction);
        }
    }


    @Override
    /**
     * Indique si une entité peut traverser cette case.
     */
    public boolean isPassable() {
        return false;
    }
}