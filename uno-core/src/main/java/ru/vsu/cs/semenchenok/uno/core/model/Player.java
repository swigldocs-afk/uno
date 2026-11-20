package ru.vsu.cs.semenchenok.uno.core.model;

import java.util.Objects;

/**
 * Игрок: имя и рука. Два игрока с одинаковым именем считаются разными (сравнение по ссылке).
 */
public final class Player {

    private final String name;
    private final Hand hand = new Hand();

    /**
     * @param name имя игрока, не пустое
     */
    public Player(String name) {
        Objects.requireNonNull(name, "name");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Имя игрока не может быть пустым");
        }
        this.name = name;
    }

    public String name() {
        return name;
    }

    public Hand hand() {
        return hand;
    }

    @Override
    public String toString() {
        return name;
    }
}