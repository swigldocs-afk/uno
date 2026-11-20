package ru.vsu.cs.semenchenok.uno.core.event;

/**
 * Игрок взял карты. Сами карты в событии не указаны: их видит только владелец руки.
 *
 * @param player имя игрока
 * @param count  сколько карт взято
 */
public record CardsDrawn(String player, int count) implements GameEvent {
}