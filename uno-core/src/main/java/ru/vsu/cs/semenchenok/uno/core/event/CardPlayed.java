package ru.vsu.cs.semenchenok.uno.core.event;

import ru.vsu.cs.semenchenok.uno.core.model.Card;

/**
 * Игрок сыграл карту.
 *
 * @param player имя игрока
 * @param card   сыгранная карта
 */
public record CardPlayed(String player, Card card) implements GameEvent {
}