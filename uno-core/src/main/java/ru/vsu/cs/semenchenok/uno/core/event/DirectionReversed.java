package ru.vsu.cs.semenchenok.uno.core.event;

import ru.vsu.cs.semenchenok.uno.core.model.Direction;

/**
 * Направление хода изменилось.
 *
 * @param direction новое направление
 */
public record DirectionReversed(Direction direction) implements GameEvent {
}