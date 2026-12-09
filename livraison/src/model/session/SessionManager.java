package model.session;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import model.board.BoardElement;
import model.board.GameBoard;
import model.observer.MatrixListener;

/**
 * Rassemble le plateau principal et les proxys (vues du plateau) de tous les acteurs.
 *
 * Il écoute le plateau principal : chaque acteur posé dessus qui a un proxy (ProxyHolder) est enregistré.
 * Il doit donc être créé AVANT de peupler le plateau.
 *
 * Un acteur supprimé du plateau (mort) garde son proxy enregistré : sa vue reste consultable.
 */
public class SessionManager implements MatrixListener {

    private static final String NULL_BOARD_MESSAGE = "The main board must not be null";

    private final GameBoard mainBoard;

    /** Proxy de chaque acteur, dans l'ordre où les acteurs ont été posés. */
    private final Map<BoardElement, GameBoard> proxies = new LinkedHashMap<>();

    /**
     * @param mainBoard le plateau principal (à créer avant de le peupler)
     */
    public SessionManager(GameBoard mainBoard) {
        this.mainBoard = Objects.requireNonNull(mainBoard, NULL_BOARD_MESSAGE);

        // en dernier, une fois l'objet complètement initialisé
        mainBoard.addListener(this);
    }

    /** @return le plateau principal */
    public GameBoard getMainBoard() {
        return mainBoard;
    }

    /**
     * @param actor l'acteur
     * @return le proxy de l'acteur, ou null s'il n'est pas enregistré
     */
    public GameBoard getProxy(BoardElement actor) {
        return proxies.get(actor);
    }

    /** @return les proxys de tous les acteurs enregistrés (non modifiable) */
    public Collection<GameBoard> getAllProxys() {
        return Collections.unmodifiableCollection(proxies.values());
    }

    @Override
    /**
     * Réagit à l'ajout d'un élément dans la matrice.
     * @param e l'élément concerné
     */
    public void addedElement(Object e) {
        if (!(e instanceof ProxyHolder) || !(e instanceof BoardElement)) {
            return;
        }

        GameBoard proxy = ((ProxyHolder) e).getProxy();

        // putIfAbsent : un déplacement (suppression puis ajout) ne change rien
        if (proxy != null) {
            proxies.putIfAbsent((BoardElement) e, proxy);
        }
    }

    @Override
    /**
     * Réagit au retrait d'un élément de la matrice.
     * @param e l'élément concerné
     * @param i la ligne
     * @param j la colonne
     */
    public void removedElement(Object e, int i, int j) {
        // rien à faire : le proxy d'un acteur mort reste consultable
    }

    @Override
    /**
     * Réagit à une modification du modèle observé.
     * @param source la source ayant modifié le modèle
     */
    public void modelUpdate(Object source) {
        // rien à faire : seuls les ajouts comptent
    }
}
