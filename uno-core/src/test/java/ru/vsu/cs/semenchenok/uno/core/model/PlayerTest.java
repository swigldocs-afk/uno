package ru.vsu.cs.semenchenok.uno.core.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {

    @Test
    void blankNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Player("  "));
    }

    @Test
    void playersWithSameNameHaveSeparateHands() {
        Player first = new Player("Аня");
        Player second = new Player("Аня");
        first.hand().add(new Card(Color.RED, NumberKinds.of(1)));
        assertTrue(second.hand().isEmpty());
        assertNotEquals(first, second);
    }
}