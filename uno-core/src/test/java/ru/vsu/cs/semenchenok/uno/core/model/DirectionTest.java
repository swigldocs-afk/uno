package ru.vsu.cs.semenchenok.uno.core.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DirectionTest {

    @Test
    void reversedSwapsDirectionAndTwiceReturnsBack() {
        assertEquals(Direction.COUNTER_CLOCKWISE, Direction.CLOCKWISE.reversed());
        assertEquals(Direction.CLOCKWISE, Direction.CLOCKWISE.reversed().reversed());
    }
}