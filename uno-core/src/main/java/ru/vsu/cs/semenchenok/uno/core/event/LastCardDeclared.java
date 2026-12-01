package ru.vsu.cs.semenchenok.uno.core.event;

/**
 * Игрок объявил, что у него осталась последняя карта.
 *
 * @param player имя игрока
 */
public record LastCardDeclared(String player) implements GameEvent {
}