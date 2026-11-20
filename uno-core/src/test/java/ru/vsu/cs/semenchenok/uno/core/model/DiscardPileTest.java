package ru.vsu.cs.semenchenok.uno.core.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DiscardPileTest {

    private static Card card(Color color, int digit) {
        return new Card(color, NumberKinds.of(digit));
    }

    @Test
    void topOfEmptyPileThrows() {
        assertThrows(IllegalStateException.class, () -> new DiscardPile().top());
    }

    @Test
    void topIsLastPutCard() {
        DiscardPile pile = new DiscardPile();
        pile.put(card(Color.RED, 1));
        pile.put(card(Color.BLUE, 2));
        assertEquals(card(Color.BLUE, 2), pile.top());
    }

    @Test
    void takeAllExceptTopLeavesOnlyTop() {
        DiscardPile pile = new DiscardPile();
        pile.put(card(Color.RED, 1));
        pile.put(card(Color.GREEN, 3));
        pile.put(card(Color.BLUE, 2));
        List<Card> taken = pile.takeAllExceptTop();
        assertEquals(List.of(card(Color.RED, 1), card(Color.GREEN, 3)), taken);
        assertEquals(1, pile.size());
        assertEquals(card(Color.BLUE, 2), pile.top());
    }

    @Test
    void takeAllExceptTopOfSingleCardReturnsNothing() {
        DiscardPile pile = new DiscardPile();
        pile.put(card(Color.RED, 1));
        assertTrue(pile.takeAllExceptTop().isEmpty());
        assertEquals(1, pile.size());
    }
}