package model.engine;

import java.util.List;
import java.util.Objects;

/**
 * Moteur de jeu : un tour = chaque phase jouée l'une après l'autre, dans l'ordre de la liste
 * (ex. [phase des joueurs, phase des bombes]).
 *
 * Chaque phase écoute elle-même le plateau : les éléments ajoutés ou supprimés
 * (joueurs posés, bombe posée, joueur mort...) entrent ou sortent de leur phase automatiquement.
 * Les phases doivent donc être créées avant de peupler le plateau.
 *
 * La phase principale (mainIndex, en général celle des joueurs) décide de la fin de partie :
 * la partie est finie quand il ne lui reste qu'une seule entité (ou aucune).
 */
public class GameEngine {

    private static final String NULL_PHASES_MESSAGE = "The list of phases must not be null";
    private static final String BAD_MAIN_INDEX_MESSAGE = "The main phase index is out of the list: ";

    private final List<GamePhase<?>> gamePhases;
    private final int mainIndex;


    /**
     * @param gamePhases les phases, dans l'ordre où elles sont jouées à chaque tour
     * @param mainIndex  l'indice de la phase principale dans la liste (celle qui décide de la fin de partie)
     */
    public GameEngine(List<GamePhase<?>> gamePhases, int mainIndex){
        Objects.requireNonNull(gamePhases, NULL_PHASES_MESSAGE);

        if (mainIndex < 0 || mainIndex >= gamePhases.size()) {
            throw new IllegalArgumentException(BAD_MAIN_INDEX_MESSAGE + mainIndex);
        }

        // List.copyOf refuse aussi les phases null
        this.gamePhases = List.copyOf(gamePhases);
        this.mainIndex = mainIndex;
    }

    /**
     * Un tour : chaque phase joue, dans l'ordre.
     * Si la partie se termine pendant le tour, les phases suivantes ne jouent pas.
     */
    public void executeRound(){
        for (GamePhase<?> phase : gamePhases) {
            if (isOver()) {
                return;
            }
            phase.executePhase();
        }
    }

    /** Joue des tours jusqu'à la fin de la partie. */
    public void run() {
        while (!isOver()) {
            executeRound();
        }
    }

    /** @return true s'il ne reste qu'une seule entité (ou aucune) dans la phase principale */
    public boolean isOver() {
        return gamePhases.get(mainIndex).size() <= 1;
    }
}
