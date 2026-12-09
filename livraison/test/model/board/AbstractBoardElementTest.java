package model.board;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class AbstractBoardElementTest {

    // petite classe concrète pour pouvoir instancier AbstractBoardElement
    private static class TestElement extends AbstractBoardElement {

        TestElement() {
            super();
        }

        TestElement(Set<BoardElement> owners) {
            super(owners);
        }

        @Override
        public boolean isPassable() {
            return true;
        }
    }

    @Test
    void shouldHaveNoOwnersByDefault() {
        assertNull(new TestElement().getOwners());
    }

    @Test
    void shouldReturnGivenOwners() {
        BoardElement owner = new TestElement();
        Set<BoardElement> owners = new HashSet<>();
        owners.add(owner);

        TestElement element = new TestElement(owners);

        assertEquals(1, element.getOwners().size());
        assertTrue(element.getOwners().contains(owner));
    }

    @Test
    void shouldNotAllowModifyingOwners() {
        Set<BoardElement> owners = new HashSet<>();
        owners.add(new TestElement());

        TestElement element = new TestElement(owners);

        assertThrows(UnsupportedOperationException.class,
                () -> element.getOwners().add(new TestElement()));
    }
}
