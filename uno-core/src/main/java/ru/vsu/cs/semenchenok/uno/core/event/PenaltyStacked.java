package ru.vsu.cs.semenchenok.uno.core.event;

/**
 * Накопленный штраф вырос.
 *
 * @param target имя игрока, которому он достанется, если тот не ответит
 * @param total  сколько карт составляет штраф теперь
 */
public record PenaltyStacked(String target, int total) implements GameEvent {
}