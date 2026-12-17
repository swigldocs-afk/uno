package ru.vsu.cs.semenchenok.uno.core.journal;

import ru.vsu.cs.semenchenok.uno.core.model.Card;

import java.util.List;
import java.util.Objects;

/**
 * Журнал партии: всё, что нужно, чтобы воспроизвести её с нуля.
 *
 * @param seed        зерно генератора партии
 * @param playerNames имена игроков по порядку хода
 * @param deck        начальная колода в порядке, переданном в {@code Game} (до перетасовки)
 * @param moves       ходы по порядку
 */
public record GameJournal(long seed, List<String> playerNames, List<Card> deck, List<Move> moves) {

    public GameJournal {
        playerNames = List.copyOf(Objects.requireNonNull(playerNames, "playerNames"));
        deck = List.copyOf(Objects.requireNonNull(deck, "deck"));
        moves = List.copyOf(Objects.requireNonNull(moves, "moves"));
    }
}