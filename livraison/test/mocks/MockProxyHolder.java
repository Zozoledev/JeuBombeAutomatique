package mocks;

import model.board.GameBoard;
import model.session.ProxyHolder;

/**
 * Mock d'un acteur qui possède un proxy : le proxy est un MockGameBoard par défaut,
 * le test peut le changer (ex. null).
 */
public class MockProxyHolder extends MockElement implements ProxyHolder {

    public GameBoard proxy = new MockGameBoard();

    @Override
    public GameBoard getProxy() {
        return proxy;
    }
}
