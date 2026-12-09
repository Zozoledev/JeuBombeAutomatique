package model.orders;

/**
 * Définit un contrat générique du modèle du jeu.
 * @param <T> le type des éléments manipulés
 */
public interface OrderMaker<T> {

    T getNext();
    
    boolean hasNext();

    void add(T elm);

    boolean remove(T elm);

    void reset();

    int size();
}