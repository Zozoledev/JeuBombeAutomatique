package model.engine;


import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

import model.board.GameBoard;
import model.orders.OrderMaker;


/**
 * Phase de jeu : chaque acteur joue une fois, dans l'ordre donné par l'OrderMaker,
 * avec une pause entre deux acteurs.
 *
 * Un appel à executePhase() = un tour. Au début du tour, l'ordre est réinitialisé (reset) :
 * on repart du premier acteur, et les acteurs ajoutés depuis le tour précédent sont intégrés.
 *
 * La phase s'abonne au plateau principal et ne garde que les éléments de son type.
 * Elle doit être créée AVANT de peupler le plateau : les éléments posés avant sa création
 * ne sont pas pris en compte.
 */
/**
 * Définit un contrat générique du modèle du jeu.
 * @param <T> le type des éléments manipulés
 */
public class OrderedGamePhase<T extends ActionMaker> implements GamePhase<T>{

    private static final String NULL_TYPE_MESSAGE = "The type of the phase must not be null";
    private static final String NULL_BOARD_MESSAGE = "The master board must not be null";
    private static final String NULL_ORDER_MESSAGE = "The order maker must not be null";
    private static final String NEGATIVE_PAUSE_MESSAGE = "The pause must not be negative";

    private final Class<T> type;
    private final OrderMaker<T> actionMakers;
    private final long pauseMillis;

    /**
     * Éléments supprimés du plateau, pas encore retirés de la phase : si l'élément est rajouté juste après,
     * c'était un déplacement et le retrait est annulé ; sinon il est confirmé par confirmRemovals().
     */
    private final Set<T> removalsToConfirm = new LinkedHashSet<>();


    /**
     * @param type        le type des acteurs de cette phase, ex. PlayerActor.class
     * @param masterBoard le plateau principal, auquel la phase s'abonne (à créer avant de le peupler)
     * @param pauses      la pause entre deux acteurs, en secondes (0 = pas de pause)
     * @param orderMaker  l'ordre dans lequel les acteurs jouent
     */
    public OrderedGamePhase(Class<T> type, GameBoard masterBoard, int pauses, OrderMaker<T> orderMaker){
        Objects.requireNonNull(masterBoard, NULL_BOARD_MESSAGE);
        if (pauses < 0) {
            throw new IllegalArgumentException(NEGATIVE_PAUSE_MESSAGE);
        }
        this.type = Objects.requireNonNull(type, NULL_TYPE_MESSAGE);
        this.actionMakers = Objects.requireNonNull(orderMaker, NULL_ORDER_MESSAGE);
        this.pauseMillis = pauses * 1000L;

        // en dernier, une fois la phase complètement initialisée
        masterBoard.addListener(this);
    }


    @Override
    /**
     * Exécute la phase courante.
     */
    public void executePhase() {
        confirmRemovals();

        // début du tour : on repart du premier acteur et on intègre ceux ajoutés depuis le tour précédent
        actionMakers.reset();

        while (true) {
            // un acteur a pu mourir pendant le tour : il ne doit plus jouer
            confirmRemovals();

            if (!actionMakers.hasNext()) {
                break;
            }

            actionMakers.getNext().makeAction();

            if (!pause()) {
                // thread interrompu : on arrête le tour en cours
                break;
            }
        }
    }

    /** Retire de l'ordre les éléments supprimés du plateau qui n'ont pas été rajoutés (pas un déplacement). */
    private void confirmRemovals() {
        for (T removed : removalsToConfirm) {
            actionMakers.remove(removed);
        }
        removalsToConfirm.clear();
    }

    /**
     * @return false si le thread a été interrompu pendant la pause
     */
    private boolean pause() {
        if (pauseMillis == 0) {
            return true;
        }

        try {
            Thread.sleep(pauseMillis);
            return true;
        } catch (InterruptedException e) {
            // on remet le drapeau pour que l'appelant sache qu'il y a eu une interruption
            Thread.currentThread().interrupt();
            return false;
        }
    }

    @Override
    /**
     * Ajoute un élément à l'ordre ou à la collection concernée.
     * @param actionMaker le paramètre utilisé pour cette opération
     */
    public void add(T actionMaker) {
        this.actionMakers.add(actionMaker);

    }

    @Override
    /**
     * Retire un élément du modèle.
     * @param actionMaker le paramètre utilisé pour cette opération
     */
    public void remove(T actionMaker) {
        actionMakers.remove(actionMaker);

    }

    /**
     * Confirme d'abord les retraits en attente : à appeler entre deux actions
     * (pas au milieu d'un déplacement, où l'élément est supprimé puis rajouté).
     */
    @Override
    /**
     * Retourne le nombre d'éléments disponibles.
     */
    public int size() {
        confirmRemovals();
        return actionMakers.size();
    }

    @Override
    /**
     * Réagit à l'ajout d'un élément dans la matrice.
     * @param e l'élément concerné
     */
    public void addedElement(Object e) {
        if (!type.isInstance(e)) {
            return;
        }

        T element = type.cast(e);

        // supprimé puis rajouté : c'est un déplacement, l'élément garde sa place dans l'ordre
        if (removalsToConfirm.remove(element)) {
            return;
        }

        add(element);
    }

    @Override
    /**
     * Réagit au retrait d'un élément de la matrice.
     * @param e l'élément concerné
     * @param i la ligne
     * @param j la colonne
     */
    public void removedElement(Object e, int i, int j) {
        if (type.isInstance(e)) {
            removalsToConfirm.add(type.cast(e));
        }
    }

    @Override
    /**
     * Réagit à une modification du modèle observé.
     * @param source la source ayant modifié le modèle
     */
    public void modelUpdate(Object source) {
        // rien à faire : seuls les ajouts et suppressions changent la phase
    }
}
