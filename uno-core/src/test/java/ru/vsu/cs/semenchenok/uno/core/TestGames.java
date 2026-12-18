package ru.vsu.cs.semenchenok.uno.core;

import ru.vsu.cs.semenchenok.uno.core.model.*;
import ru.vsu.cs.semenchenok.uno.core.random.SeededRandom;

import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

/**
 * Помощники для тестов: быстро собрать партию и подставить руку или верхнюю карту.
 */
public final class TestGames {

    private TestGames() {
    }

    public static Card card(Color color, int digit) {
        return new Card(color, NumberKinds.of(digit));
    }

    /** Партия с полной колодой, игроки P1, P2, ... Не начата. */
    public static Game newGame(int playerCount, long seed) {
        List<Player> players = IntStream.rangeClosed(1, playerCount)
                .mapToObj(i -> new Player("P" + i)).toList();
        return new Game(players, StandartDeck.fullDeck(), new SeededRandom(seed));
    }

    /** Начатая партия с зерном 1. Ходит P1. */
    public static Game started(int playerCount) {
        Game game = newGame(playerCount, 1);
        game.start();
        return game;
    }

    /** Заменяет руку игрока на заданные карты (прежние карты просто исчезают). */
    public static void setHand(Player player, Card... cards) {
        for (Card old : List.copyOf(player.hand().cards())) {
            player.hand().remove(old);
        }
        for (Card card : cards) {
            player.hand().add(card);
        }
    }

    /** Кладёт карту на сброс и задаёт активный цвет. */
    public static void setTop(Game game, Card top, Color activeColor) {
        game.discardPile().put(top);
        game.setActiveColor(activeColor);
    }
}