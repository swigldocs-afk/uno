package ru.vsu.cs.semenchenok.uno.core.event;

import ru.vsu.cs.semenchenok.uno.core.model.Card;

import java.util.List;

/**
 * Партия началась: карты розданы, открыта первая карта.
 *
 * @param playerNames имена игроков по порядку хода
 * @param firstCard   открытая первая карта сброса
 * @param firstPlayer имя игрока, который ходит первым
 */
public record GameStarted(List<String> playerNames, Card firstCard, String firstPlayer) implements GameEvent {
}