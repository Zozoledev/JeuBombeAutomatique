package model.orders;

import java.util.*;

/**
 * Représente une partie générique du modèle du jeu.
 * @param <T> le type des éléments manipulés
 */
public class RandomOrder<T> extends AbstractOrderMaker<T> {

    private static final String NULL_RANDOM_MESSAGE =
        "The random generator must not be null";

    private final Random random;

    /**
     * Construit l’élément correspondant.
     * @param list la liste d'éléments constituant l'ordre
     */
    public RandomOrder(List<T> list) {

        this(list, new Random());
    }

    /**
     * Construit l’élément correspondant.
     * @param list la liste d'éléments constituant l'ordre
     * @param random le générateur aléatoire
     */
    public RandomOrder(List<T> list, Random random) {

        super(list);
        this.random = Objects.requireNonNull(
            random, 
            NULL_RANDOM_MESSAGE
        );
        Collections.shuffle(elements, this.random);
    }

    @Override
    /**
     * Réinitialise l'ordre de parcours.
     */
    public void reset() {

        current = 0;
        this.addAllFromAdded();
        Collections.shuffle(elements, random);
    }
}