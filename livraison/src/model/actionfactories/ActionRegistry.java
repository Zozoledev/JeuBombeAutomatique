package model.actionfactories;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import model.board.BoardElement;
import model.board.EditableGameBoard;
import model.entities.Bomb;
import model.entities.Mine;
import model.gameactions.*;
import model.stats.StatHolder;
import model.stats.StatRegistry;
import model.stats.Variable;

/** Représente un élément du modèle du jeu. */
public class ActionRegistry {

    private static final String UNKNOWN_TYPE_MESSAGE = "No action registered for type: ";
    private static final String BAD_DIRECTION_MESSAGE = "Direction not allowed for ";

    /** Registre principal, initialisé avec les valeurs par défaut. */
    public static final ActionRegistry MAIN_REGISTRY = createMainRegistry();

    private static ActionRegistry createMainRegistry() {
        ActionRegistry registry = new ActionRegistry(new HashMap<>());
        registry.initDefaultActions();
        return registry;
    }


    /** Fabrique de chaque type d'action. */
    private Map<Integer, ActionFactory> registre;

    /** Directions autorisées pour chaque type d'action. */
    private Map<Integer, List<Direction>> directions = new HashMap<>();


    /**
     * Construit l’élément correspondant.
     * @param registre la table associée au registre
     */
    public ActionRegistry(Map<Integer, ActionFactory> registre) {
        this.registre = new HashMap<>(registre);
    }


    /**
     * Enregistre une fabrique d'action avec son type et ses directions possibles.
     *
     * @param type       le type de l'action
     * @param allowed    les directions dans lesquelles l'action peut être faite
     * @param factory    la fabrique qui crée l'action
     */
    public void register(ActionType type, List<Direction> allowed, ActionFactory factory) {
        registre.put(type.ordinal(), factory);
        directions.put(type.ordinal(), List.copyOf(allowed));
    }

    /**
     * Enregistre une action sans direction (WAIT, EXPLODE...).
     */
    public void register(ActionType type, ActionFactory factory) {
        register(type, Direction.ONLY_NONE, factory);
    }

    /**
     * Actions des éléments qui durent (joueurs, bombes...).
     * Les éléments qui font une seule action puis disparaissent (mine, potion) créent leur action
     * eux-mêmes au moment où ils sont déclenchés (voir AbstractEventEntity).
     */
    public void initDefaultActions() {
        // withCost(...) : l'action coûte ACTIONCOST d'énergie (et tue l'acteur s'il tombe à 0)
        register(ActionType.MOVE, Direction.CARDINALS,
                withCost((board, actor, d) -> new MoveAction(d.getDi(), d.getDj(), actor, board)));

        register(ActionType.SHOOT, Direction.CARDINALS,
                withCost(withStock(Variable.AMOUNTOFARROW, ActionRegistry::createShoot)));

        // bouclier : protège des dégâts jusqu'au prochain tour de l'acteur
        register(ActionType.SHIELD,
                withCost(withStock(Variable.AMOUNTOFSHIELDS, (board, actor, d) -> new ShieldAction((StatHolder) actor))));

        // actions gratuites
        register(ActionType.WAIT, (board, actor, d) -> new WaitAction());

        register(ActionType.EXPLODE, (board, actor, d) -> createExplosion(board, actor));

        // une munition = une ligne
        // cachées : owners = {poseur} -> seul le poseur les voit
        registerPlace(ActionType.PLACE_MINE, Variable.AMOUNTOFMINES,
                (board, owner) -> Mine.createMine(StatRegistry.MAIN_REGISTRY, board, Set.of(owner)));

        registerPlace(ActionType.PLACE_BOMB, Variable.AMOUNTOFBOMBS,
                (board, owner) -> Bomb.createBomb(StatRegistry.MAIN_REGISTRY, board, Set.of(owner)));

        // visibles : owners = null -> tout le monde les voit (même stock que les cachées)
        registerPlace(ActionType.PLACE_VISIBLE_MINE, Variable.AMOUNTOFMINES,
                (board, owner) -> Mine.createMine(StatRegistry.MAIN_REGISTRY, board, null));

        registerPlace(ActionType.PLACE_VISIBLE_BOMB, Variable.AMOUNTOFBOMBS,
                (board, owner) -> Bomb.createBomb(StatRegistry.MAIN_REGISTRY, board, null));
    }

    /**
     * Enregistre une action de pose, possible sur les 8 cases autour du poseur.
     *
     * @param type          le type de l'action, ex. ActionType.PLACE_MINE
     * @param stock         la stat à décrémenter à chaque pose, ex. Variable.AMOUNTOFMINES
     * @param entityFactory la fabrique de l'entité posée
     */
    public void registerPlace(ActionType type, Variable stock, EntityFactory entityFactory) {
        register(type, Direction.AROUND, withCost(withStock(stock, (board, actor, d) ->
                new PlaceAction(d.getDi(), d.getDj(), entityFactory, (StatHolder) actor, board))));
    }

    /**
     * Transforme une fabrique pour que ses actions consomment une unité d'un stock de l'acteur.
     *
     * @param stock   la stat du stock, ex. Variable.AMOUNTOFMINES
     * @param factory la fabrique d'origine
     * @return une fabrique qui crée les mêmes actions, mais limitées par le stock
     */
    private static ActionFactory withStock(Variable stock, ActionFactory factory) {
        return (board, actor, d) -> new StockAction(factory.create(board, actor, d), (StatHolder) actor, stock);
    }

    /**
     * Transforme une fabrique pour que ses actions coûtent ACTIONCOST d'énergie à l'acteur.
     *
     * @param factory la fabrique d'origine
     * @return une fabrique qui crée les mêmes actions, mais payantes
     */
    private static ActionFactory withCost(ActionFactory factory) {
        return (board, actor, d) -> new CostlyAction(factory.create(board, actor, d), actor, board);
    }

    private static GameAction createShoot(EditableGameBoard board, BoardElement actor, Direction direction) {

        StatHolder shooter = (StatHolder) actor;
        return new ShootAction(direction.name(), shooter.getStat(Variable.SHOOTRANGE.ordinal()), shooter, board);
    }

    /**
     * Explosion : DamageAction sur les 8 cases autour de l'acteur, puis DieAction de l'acteur.
     */
    private static GameAction createExplosion(EditableGameBoard board, BoardElement actor) {

        List<GameAction> actions = new ArrayList<>();

        for (Direction d : Direction.AROUND) {
            actions.add(new DamageAction((StatHolder) actor, d.getDi(), d.getDj(), board));
        }

        actions.add(new DieAction(board, actor));

        return new CompositeAction(actions);
    }

    /**
     * Récupère la fabrique d'une action à partir de son type.
     *
     * @param type le type de l'action
     * @return la fabrique correspondante, ou null si elle n'est pas enregistrée
     */
    public ActionFactory get(ActionType type) {

        return registre.get(type.ordinal());
    }

    /**
     * @param type le type de l'action
     * @return les directions autorisées pour ce type (liste vide s'il n'est pas enregistré)
     */
    public List<Direction> getDirections(ActionType type) {

        return directions.getOrDefault(type.ordinal(), List.of());
    }

    /**
     * Crée l'action d'un type donné, dans une direction, pour un acteur sur un plateau.
     *
     * @param type      le type de l'action
     * @param direction la direction de l'action
     * @param board     le plateau sur lequel agit l'action
     * @param actor     l'élément qui fait l'action
     * @return l'action créée
     */
    public GameAction create(ActionType type, Direction direction, EditableGameBoard board, BoardElement actor) {

        ActionFactory factory = registre.get(type.ordinal());

        if (factory == null) {
            throw new IllegalArgumentException(UNKNOWN_TYPE_MESSAGE + type);
        }
        if (!getDirections(type).contains(direction)) {
            throw new IllegalArgumentException(BAD_DIRECTION_MESSAGE + type + ": " + direction);
        }

        return factory.create(board, actor, direction);
    }

    /**
     * Crée une action sans direction (WAIT, EXPLODE...).
     */
    public GameAction create(ActionType type, EditableGameBoard board, BoardElement actor) {

        return create(type, Direction.NONE, board, actor);
    }

    /**
     * Crée l'action d'un type dans TOUTES ses directions autorisées.
     * Ex. PLACE_MINE donne 8 actions, MOVE en donne 4, WAIT en donne 1.
     *
     * @return les actions créées, rangées par clé (type, direction)
     */
    public Map<ActionKey, GameAction> createAll(ActionType type, EditableGameBoard board, BoardElement actor) {

        Map<ActionKey, GameAction> actions = new LinkedHashMap<>();

        for (Direction d : getDirections(type)) {
            actions.put(new ActionKey(type, d), create(type, d, board, actor));
        }

        return actions;
    }
}
