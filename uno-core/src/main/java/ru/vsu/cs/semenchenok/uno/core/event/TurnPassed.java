package ru.vsu.cs.semenchenok.uno.core.event;

/**
 * Игрок передал ход, не сыграв карту (взял карту из колоды).
 *
 * @param player имя игрока
 */
public record TurnPassed(String player) implements GameEvent {
}