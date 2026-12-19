package ru.vsu.cs.semenchenok.uno.core.stats;

/**
 * Итог одной партии серии.
 *
 * @param seed   зерно партии
 * @param winner имя победителя
 * @param points очки победителя
 * @param moves  сколько ходов сделано в партии
 */
public record GameResult(long seed, String winner, int points, int moves) {
}
