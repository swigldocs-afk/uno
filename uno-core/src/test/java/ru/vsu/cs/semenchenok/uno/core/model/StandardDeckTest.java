package ru.vsu.cs.semenchenok.uno.core.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StandardDeckTest {

    @Test
    void hasSeventySixNumberCards() {
        assertEquals(76, StandartDeck.numberCards().size());
    }

    @Test
    void hasNineteenCardsOfEachColor() {
        List<Card> cards = StandartDeck.numberCards();
        for (Color color : Color.regularColors()) {
            assertEquals(19, cards.stream().filter(card -> card.color() == color).count());
        }
    }

    @Test
    void hasOneZeroAndTwoOfEachOtherDigitPerColor() {
        List<Card> cards = StandartDeck.numberCards();
        for (Color color : Color.regularColors()) {
            assertEquals(1, cards.stream().filter(card -> card.equals(new Card(color, NumberKinds.of(0)))).count());
            for (int digit = 1; digit <= 9; digit++) {
                Card expected = new Card(color, NumberKinds.of(digit));
                assertEquals(2, cards.stream().filter(card -> card.equals(expected)).count());
            }
        }
    }
}