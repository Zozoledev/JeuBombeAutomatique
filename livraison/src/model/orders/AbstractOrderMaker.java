package model.orders;

import java.util.*;

/**
 * Représente une partie générique du modèle du jeu.
 * @param <T> le type des éléments manipulés
 */
public abstract class AbstractOrderMaker<T> implements OrderMaker<T> {

    private static final String NULL_LIST_MESSAGE =
        "The list of elements must not be null";
    private static final String NO_NEXT_ELEMENT_MESSAGE =
        "There is no next element";

    /** Valeur publique utilisée par le modèle : elements. */
    protected final List<T> elements;

    /** Valeur publique utilisée par le modèle : addeds. */
    protected final Queue<T> addeds = new ArrayDeque<>();

    /** Valeur publique utilisée par le modèle : current. */
    protected int current;

    /**
     * Construit l’élément correspondant.
     * @param elms les éléments constituant l'ordre
     */
    public AbstractOrderMaker(List<T> elms) {
        
        Objects.requireNonNull(elms, NULL_LIST_MESSAGE);

        elements = new ArrayList<>(elms);
        current = 0;
    }

    @Override 
    /**
     * Indique si l'ordre contient encore un élément à parcourir.
     */
    public boolean hasNext() {

        return current < elements.size();
    }

    @Override
    /**
     * Ajoute un élément à l'ordre ou à la collection concernée.
     * @param element l'élément à ajouter ou retirer
     */
    public void add(T element) {

        addeds.offer(element);
    }

    @Override
    /**
     * Retourne le nombre d'éléments disponibles.
     */
    public int size() {

        return elements.size() + addeds.size();
    }

    @Override
    /**
     * Retourne le prochain élément selon l'ordre établi.
     */
    public T getNext() {

        if (!hasNext()) {
 
            throw new NoSuchElementException(
                NO_NEXT_ELEMENT_MESSAGE
            );
        }


        T res = elements.get(current);
        current++;
        return res;
    }

    /**
     * Retire l'élément de l'ordre, et aussi de la file des éléments ajoutés
     * mais pas encore intégrés (sinon il reviendrait au prochain reset).
     *
     * @return true si l'élément était dans l'ordre ou dans la file d'attente
     */
    @Override
    /**
     * Retire un élément du modèle.
     * @param element l'élément à ajouter ou retirer
     */
    public boolean remove(T element) {

        boolean removedFromAddeds = addeds.remove(element);

        int index = elements.indexOf(element);
        if (index == -1) {

            return removedFromAddeds;
        }


        elements.remove(index);

        if (index < current) {

            current -= 1;
        }

        return true;
    }


    /**
     * Ajoute l'élément concerné au modèle.
     */
    protected void addAllFromAdded() {

        while (!addeds.isEmpty()) {

            elements.add(addeds.poll());
        }
    }
}