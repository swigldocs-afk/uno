package ru.vsu.cs.semenchenok.uno.core.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HandTest {

    private static Card card(Color color, int digit) {
        return new Card(color, NumberKinds.of(digit));
    }

    @Test
    void removingAbsentCardThrows() {
        Hand hand = new Hand();
        hand.add(card(Color.RED, 5));
        assertThrows(IllegalArgumentException.class, () -> hand.remove(card(Color.BLUE, 5)));
    }

    @Test
    void removeTakesOnlyOneOfTwoEqualCards() {
        Hand hand = new Hand();
        hand.add(card(Color.RED, 5));
        hand.add(card(Color.RED, 5));
        hand.remove(card(Color.RED, 5));
        assertEquals(1, hand.size());
        assertTrue(hand.contains(card(Color.RED, 5)));
    }

    @Test
    void pointsAreSumOfCards() {
        Hand hand = new Hand();
        hand.add(card(Color.RED, 5));
        hand.add(card(Color.GREEN, 7));
        assertEquals(12, hand.points());
    }

    @Test
    void sortedOrdersByColorThenPointsWithoutChangingHand() {
        Hand hand = new Hand();
        hand.add(card(Color.BLUE, 3));
        hand.add(card(Color.RED, 9));
        hand.add(card(Color.RED, 2));
        assertEquals(
                List.of(card(Color.RED, 2), card(Color.RED, 9), card(Color.BLUE, 3)),
                hand.sorted(CardOrder.BY_COLOR_THEN_POINTS));
        assertEquals(card(Color.BLUE, 3), hand.cards().get(0));
    }

    @Test
    void cardsViewIsUnmodifiable() {
        Hand hand = new Hand();
        assertThrows(UnsupportedOperationException.class, () -> hand.cards().add(card(Color.RED, 1)));
    }
}