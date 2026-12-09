package model.entities;

import java.util.Objects;
import java.util.Set;

import model.actionfactories.ActionRegistry;
import model.actionfactories.ActionType;
import model.stats.StatRegistry;
import model.stats.Variable;

/**
 * Enregistre dans un registre d'actions les poses de mines et de bombes.
 *
 * Ces actions créent des entités (Mine, Bomb) : elles sont enregistrées ici, et pas dans ActionRegistry,
 * pour que model.actionfactories ne dépende pas de model.entities (pas de dépendance circulaire).
 *
 * À appeler une fois au démarrage, AVANT de créer les joueurs :
 * sinon les joueurs n'ont aucune action de pose.
 */
public final class PlaceActions {

    private static final String NULL_REGISTRY_MESSAGE = "The action registry must not be null";

    private PlaceActions() {
    }

    /**
     * @param registry le registre dans lequel enregistrer les poses, en général ActionRegistry.MAIN_REGISTRY
     */
    public static void registerAll(ActionRegistry registry) {
        Objects.requireNonNull(registry, NULL_REGISTRY_MESSAGE);

        // une munition = une ligne
        // cachées : owners = {poseur} -> seul le poseur les voit
        registry.registerPlace(ActionType.PLACE_MINE, Variable.AMOUNTOFMINES,
                (board, owner) -> Mine.createMine(StatRegistry.MAIN_REGISTRY, board, Set.of(owner)));

        registry.registerPlace(ActionType.PLACE_BOMB, Variable.AMOUNTOFBOMBS,
                (board, owner) -> Bomb.createBomb(StatRegistry.MAIN_REGISTRY, board, Set.of(owner)));

        // visibles : owners = null -> tout le monde les voit (même stock que les cachées)
        registry.registerPlace(ActionType.PLACE_VISIBLE_MINE, Variable.AMOUNTOFMINES,
                (board, owner) -> Mine.createMine(StatRegistry.MAIN_REGISTRY, board, null));

        registry.registerPlace(ActionType.PLACE_VISIBLE_BOMB, Variable.AMOUNTOFBOMBS,
                (board, owner) -> Bomb.createBomb(StatRegistry.MAIN_REGISTRY, board, null));
    }
}
