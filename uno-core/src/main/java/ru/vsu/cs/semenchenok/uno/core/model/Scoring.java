package ru.vsu.cs.semenchenok.uno.core.model;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Подсчёт очков в конце партии.
 */
public final class Scoring {

    private Scoring() {
    }

    /**
     * @param game   партия
     * @param winner победитель
     * @return сумма очков карт, оставшихся в руках всех остальных игроков
     */
    public static int winnerPoints(Game game, Player winner) {
        return game.players().stream()
                .filter(player -> player != winner)
                .mapToInt(player -> player.hand().points())
                .sum();
    }

    /**
     * @param game партия
     * @return очки карт в руке каждого игрока: имя -> очки, в порядке хода
     */
    public static Map<String, Integer> handPoints(Game game) {
        return game.players().stream().collect(Collectors.toMap(
                Player::name, player -> player.hand().points(), (a, b) -> a, LinkedHashMap::new));
    }
}