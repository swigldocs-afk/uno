package ru.vsu.cs.semenchenok.uno.core.event;

/**
 * Колода закончилась, сброс (кроме верхней карты) перетасован и стал новой колодой.
 *
 * @param cardCount сколько карт вернулось в колоду
 */
public record DeckReshuffled(int cardCount) implements GameEvent {
}