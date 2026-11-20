package ru.vsu.cs.semenchenok.uno.core.model;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class DeckTest {

    private static Card card(Color color, int digit) {
        return new Card(color, NumberKinds.of(digit));
    }

    @Test
    void sameSeedGivesSameOrder() {
        Deck first = new Deck(StandartDeck.numberCards());
        Deck second = new Deck(StandartDeck.numberCards());
        first.shuffle(new Random(42));
        second.shuffle(new Random(42));
        assertEquals(first.cards(), second.cards());
    }

    @Test
    void differentSeedsGiveDifferentOrder() {
        Deck first = new Deck(StandartDeck.numberCards());
        Deck second = new Deck(StandartDeck.numberCards());
        first.shuffle(new Random(1));
        second.shuffle(new Random(2));
        assertNotEquals(first.cards(), second.cards());
    }

    @Test
    void shuffleKeepsAllCards() {
        Deck deck = new Deck(StandartDeck.numberCards());
        List<Card> before = deck.cards().stream().sorted(CardOrder.BY_COLOR_THEN_POINTS).toList();
        deck.shuffle(new Random(7));
        List<Card> after = deck.cards().stream().sorted(CardOrder.BY_COLOR_THEN_POINTS).toList();
        assertEquals(before, after);
    }

    @Test
    void drawTakesTopCardAndShrinksDeck() {
        Deck deck = new Deck(List.of(card(Color.RED, 1), card(Color.BLUE, 2)));
        assertEquals(card(Color.BLUE, 2), deck.draw());
        assertEquals(1, deck.size());
    }

    @Test
    void drawFromEmptyDeckThrows() {
        Deck deck = new Deck(List.of());
        assertThrows(IllegalStateException.class, deck::draw);
    }

    @Test
    void addedCardsGoOnTop() {
        Deck deck = new Deck(List.of(card(Color.RED, 1)));
        deck.addAll(List.of(card(Color.GREEN, 4), card(Color.YELLOW, 6)));
        assertEquals(card(Color.YELLOW, 6), deck.draw());
        assertEquals(3 - 1, deck.size());
    }
}