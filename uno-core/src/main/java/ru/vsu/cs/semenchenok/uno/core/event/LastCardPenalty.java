package ru.vsu.cs.semenchenok.uno.core.event;

/**
 * Игрок забыл объявить последнюю карту и получает штраф.
 *
 * @param player имя игрока
 * @param cards  сколько карт положено взять в качестве штрафа
 */
public record LastCardPenalty(String player, int cards) implements GameEvent {
}