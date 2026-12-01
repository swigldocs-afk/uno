package ru.vsu.cs.semenchenok.uno.core.event;

/**
 * Партия окончена.
 *
 * @param winner имя победителя
 * @param points очки победителя: сумма карт в руках остальных
 */
public record GameFinished(String winner, int points) implements GameEvent {
}