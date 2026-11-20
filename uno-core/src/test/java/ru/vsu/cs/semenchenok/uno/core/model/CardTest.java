package ru.vsu.cs.semenchenok.uno.core.model;

import org.junit.jupiter.api.Test;
import ru.vsu.cs.semenchenok.uno.core.effect.Effects;

import static org.junit.jupiter.api.Assertions.*;

class CardTest {

    private static final CardKind TEST_WILD = new CardKind("test-wild", 50, true, Effects.NONE);

    @Test
    void numberCardPointsEqualDigit() {
        assertEquals(7, new Card(Color.RED, NumberKinds.of(7)).points());
    }

    @Test
    void numberKindIsNotWild() {
        assertFalse(NumberKinds.of(3).wild());
    }

    @Test
    void numberKindRejectsDigitOutOfRange() {
        assertThrows(IllegalArgumentException.class, () -> NumberKinds.of(10));
        assertThrows(IllegalArgumentException.class, () -> NumberKinds.of(-1));
    }

    @Test
    void wildKindRequiresWildColor() {
        assertThrows(IllegalArgumentException.class, () -> new Card(Color.RED, TEST_WILD));
        assertTrue(new Card(Color.WILD, TEST_WILD).isWild());
    }

    @Test
    void regularKindRejectsWildColor() {
        assertThrows(IllegalArgumentException.class, () -> new Card(Color.WILD, NumberKinds.of(5)));
    }

    @Test
    void cardsWithSameColorAndKindAreEqual() {
        assertEquals(new Card(Color.BLUE, NumberKinds.of(5)), new Card(Color.BLUE, NumberKinds.of(5)));
        assertNotEquals(new Card(Color.BLUE, NumberKinds.of(5)), new Card(Color.GREEN, NumberKinds.of(5)));
    }

    @Test
    void kindsAreEqualById() {
        assertEquals(new CardKind("x", 1, false, Effects.NONE), new CardKind("x", 2, false, Effects.NONE));
    }

    @Test
    void kindRejectsBlankIdAndNegativePoints() {
        assertThrows(IllegalArgumentException.class, () -> new CardKind(" ", 1, false, Effects.NONE));
        assertThrows(IllegalArgumentException.class, () -> new CardKind("y", -1, false, Effects.NONE));
    }

    @Test
    void regularColorsExcludeWild() {
        assertEquals(4, Color.regularColors().size());
        assertFalse(Color.regularColors().contains(Color.WILD));
    }
}