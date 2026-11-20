package ru.vsu.cs.semenchenok.uno.core.model;

/**
 * Направление хода по кругу игроков.
 */
public enum Direction {
    CLOCKWISE(1),
    COUNTER_CLOCKWISE(-1);

    private final int step;

    Direction(int step) {
        this.step = step;
    }

    /**
     * @return смещение индекса игрока за один ход: +1 или -1
     */
    public int step() {
        return step;
    }

    /**
     * @return противоположное направление
     */
    public Direction reversed() {
        return this == CLOCKWISE ? COUNTER_CLOCKWISE : CLOCKWISE;
    }
}