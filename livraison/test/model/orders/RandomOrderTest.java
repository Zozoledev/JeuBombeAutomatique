package model.orders;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RandomOrderTest {

    private static final List<String> ELEMENTS = List.of("A", "B", "C", "D");
    private static final long SEED = 42;

    // joue un tour complet et renvoie l'ordre obtenu
    private List<String> playRound(RandomOrder<String> order) {
        List<String> round = new ArrayList<>();
        while (order.hasNext()) {
            round.add(order.getNext());
        }
        return round;
    }

    @Test
    void shouldRefuseNullRandom() {
        assertThrows(NullPointerException.class, () -> new RandomOrder<>(ELEMENTS, null));
    }

    @Test
    void shouldGiveEachElementOncePerRound() {
        RandomOrder<String> order = new RandomOrder<>(ELEMENTS, new Random(SEED));

        List<String> round = playRound(order);

        assertEquals(4, round.size());
        assertEquals(new HashSet<>(ELEMENTS), new HashSet<>(round));
    }

    @Test
    void shouldGiveSameOrderWithSameSeed() {
        RandomOrder<String> first = new RandomOrder<>(ELEMENTS, new Random(SEED));
        RandomOrder<String> second = new RandomOrder<>(ELEMENTS, new Random(SEED));

        assertEquals(playRound(first), playRound(second));
    }

    @Test
    void shouldGiveEachElementOnceAfterReset() {
        RandomOrder<String> order = new RandomOrder<>(ELEMENTS, new Random(SEED));
        playRound(order);

        order.reset();
        List<String> round = playRound(order);

        assertEquals(4, round.size());
        assertEquals(new HashSet<>(ELEMENTS), new HashSet<>(round));
    }

    @Test
    void shouldAddElementAfterReset() {
        RandomOrder<String> order = new RandomOrder<>(ELEMENTS, new Random(SEED));
        order.add("E");

        assertFalse(playRound(order).contains("E"));

        order.reset();
        List<String> round = playRound(order);
        assertTrue(round.contains("E"));
        assertEquals(5, round.size());
    }

    @Test
    void shouldRemoveElement() {
        RandomOrder<String> order = new RandomOrder<>(ELEMENTS, new Random(SEED));

        assertTrue(order.remove("B"));

        assertEquals(3, order.size());
        assertFalse(playRound(order).contains("B"));
    }
}
