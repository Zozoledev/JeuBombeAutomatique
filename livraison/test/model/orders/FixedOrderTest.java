package model.orders;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class FixedOrderTest {

    private FixedOrder<String> order;

    @BeforeEach
    void setUp() {
        order = new FixedOrder<>(List.of("A", "B", "C"));
    }

    @Test
    void shouldRefuseNullList() {
        assertThrows(NullPointerException.class, () -> new FixedOrder<String>(null));
    }

    @Test
    void shouldGiveElementsInListOrder() {
        assertEquals("A", order.getNext());
        assertEquals("B", order.getNext());
        assertEquals("C", order.getNext());
    }

    @Test
    void shouldHaveNoNextAtTheEnd() {
        order.getNext();
        order.getNext();
        order.getNext();

        assertFalse(order.hasNext());
        assertThrows(NoSuchElementException.class, () -> order.getNext());
    }

    @Test
    void shouldRestartAfterReset() {
        order.getNext();
        order.getNext();

        order.reset();

        assertEquals("A", order.getNext());
    }

    @Test
    void shouldReturnSize() {
        assertEquals(3, order.size());
    }

    @Test
    void shouldCopyGivenList() {
        List<String> list = new ArrayList<>(List.of("A", "B"));
        FixedOrder<String> copy = new FixedOrder<>(list);

        list.add("C");

        assertEquals(2, copy.size());
    }

    @Test
    void shouldAddElementOnlyAfterReset() {
        order.add("D");

        assertEquals(4, order.size());
        order.getNext();
        order.getNext();
        order.getNext();
        assertFalse(order.hasNext());

        order.reset();
        order.getNext();
        order.getNext();
        order.getNext();
        assertEquals("D", order.getNext());
    }

    @Test
    void shouldRemoveElement() {
        assertTrue(order.remove("B"));

        assertEquals(2, order.size());
        assertEquals("A", order.getNext());
        assertEquals("C", order.getNext());
    }

    @Test
    void shouldNotSkipNextWhenRemovingPlayedElement() {
        order.getNext(); // A

        order.remove("A");

        assertEquals("B", order.getNext());
    }

    @Test
    void shouldRemoveAddedElementBeforeReset() {
        order.add("D");

        assertTrue(order.remove("D"));
        assertEquals(3, order.size());
    }

    @Test
    void shouldNotRemoveAbsentElement() {
        assertFalse(order.remove("Z"));
    }
}
