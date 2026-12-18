package ru.vsu.cs.semenchenok.uno.core.random;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class SeededRandomTest {

    @Test
    void givesSameNumbersAsPlainRandomWithSameSeed() {
        Random plain = new Random(42);
        SeededRandom seeded = new SeededRandom(42);
        for (int i = 0; i < 50; i++) {
            assertEquals(plain.nextInt(100), seeded.nextInt(100));
        }
    }

    @Test
    void countsCalls() {
        SeededRandom random = new SeededRandom(1);
        assertEquals(0, random.calls());
        random.nextInt(10);
        assertTrue(random.calls() >= 1);
    }

    @Test
    void restoredGeneratorContinuesTheSameSequence() {
        SeededRandom original = new SeededRandom(5);
        for (int i = 0; i < 37; i++) {
            original.nextInt(1000);
        }
        SeededRandom restored = SeededRandom.restore(original.seed(), original.calls());
        assertEquals(original.calls(), restored.calls());
        for (int i = 0; i < 50; i++) {
            assertEquals(original.nextInt(1000), restored.nextInt(1000));
        }
    }

    @Test
    void negativeCallsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> SeededRandom.restore(1, -1));
    }
}