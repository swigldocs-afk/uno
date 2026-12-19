package ru.vsu.cs.semenchenok.uno.core.stats;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.IntSummaryStatistics;
import java.util.stream.Collectors;

/**
 * Сводка по серии партий.
 *
 * @param games         сколько партий
 * @param wins          победы по именам игроков (игроки без побед в карту не попадают)
 * @param averagePoints средние очки победителя
 * @param averageMoves  средняя длина партии в ходах
 * @param minMoves      самая короткая партия
 * @param maxMoves      самая длинная партия
 */
public record Statistics(int games, Map<String, Long> wins, double averagePoints,
                         double averageMoves, int minMoves, int maxMoves) {

    /**
     * @param results итоги партий, не пустой список
     * @return сводка
     * @throws IllegalArgumentException если список пуст
     */
    public static Statistics of(List<GameResult> results) {
        if (results.isEmpty()) {
            throw new IllegalArgumentException("Нет партий для статистики");
        }
        Map<String, Long> wins = results.stream().collect(Collectors.groupingBy(
                GameResult::winner, LinkedHashMap::new, Collectors.counting()));
        IntSummaryStatistics points = results.stream().mapToInt(GameResult::points).summaryStatistics();
        IntSummaryStatistics moves = results.stream().mapToInt(GameResult::moves).summaryStatistics();
        return new Statistics(results.size(), Map.copyOf(wins), points.getAverage(),
                moves.getAverage(), moves.getMin(), moves.getMax());
    }

    /**
     * @param player имя игрока
     * @return доля побед от 0 до 1
     */
    public double winRate(String player) {
        return (double) wins.getOrDefault(player, 0L) / games;
    }
}
