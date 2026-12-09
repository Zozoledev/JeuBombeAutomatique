package model.session;

import model.board.GameBoard;

/**
 * Élément qui possède sa propre vue du plateau (un proxy) : il n'y voit que ce qui lui est visible.
 */
public interface ProxyHolder {

    /** @return la vue du plateau de cet élément, ou null s'il n'en a pas encore */
    GameBoard getProxy();
}
