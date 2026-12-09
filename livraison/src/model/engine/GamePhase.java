package model.engine;

import model.observer.MatrixListener;

/**
 * Phase de jeu pour un type d'acteurs (joueurs, bombes...).
 *
 * Elle écoute le plateau principal : un élément de son type ajouté au plateau entre dans la phase,
 * un élément supprimé du plateau en sort. Elle doit donc être créée avant de peupler le plateau.
 */
/**
 * Définit un contrat générique du modèle du jeu.
 * @param <T> le type des éléments manipulés
 */
public interface GamePhase<T extends ActionMaker> extends MatrixListener {
    /**
     * Exécute la phase courante.
     */
    public void executePhase();
    /**
     * Ajoute un élément à l'ordre ou à la collection concernée.
     * @param t le paramètre utilisé pour cette opération
     */
    public void add(T t);
    /**
     * Retire un élément du modèle.
     * @param t le paramètre utilisé pour cette opération
     */
    public void remove(T t);

    /**
     * Retourne le nombre d'éléments disponibles.
     */
    public int size();
}
