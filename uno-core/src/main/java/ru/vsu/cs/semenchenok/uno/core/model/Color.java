package ru.vsu.cs.semenchenok.uno.core.model;

import java.util.List;

/**
 * Цвет карты. {@link #WILD} означает «без цвета» и используется только дикими картами.
 */
public enum Color {
    RED, YELLOW, GREEN, BLUE, WILD;

    /**
     * @return {@code true}, если это цвет диких карт
     */
    public boolean isWild() {
        return this == WILD;
    }

    /**
     * @return четыре обычных цвета (без wild), в фиксированном порядке
     */
    public static List<Color> regularColors() {
        return List.of(RED, YELLOW, GREEN, BLUE);
    }
}