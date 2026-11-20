package ru.vsu.cs.semenchenok.uno.core.event;

import ru.vsu.cs.semenchenok.uno.core.model.Color;

/**
 * Игрок выбрал цвет после дикой карты.
 *
 * @param player имя игрока
 * @param color  выбранный цвет
 */
public record ColorChosen(String player, Color color) implements GameEvent {
}