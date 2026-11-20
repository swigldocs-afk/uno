package ru.vsu.cs.semenchenok.uno.core.event;

/**
 * Игрок пропускает ход.
 *
 * @param player имя пропускающего игрока
 */
public record PlayerSkipped(String player) implements GameEvent {
}