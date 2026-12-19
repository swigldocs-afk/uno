package ru.vsu.cs.semenchenok.uno.core.stats;

import org.junit.jupiter.api.Test;
import ru.vsu.cs.semenchenok.uno.core.control.RandomBot;
import ru.vsu.cs.semenchenok.uno.core.control.SimpleBot;
import ru.vsu.cs.semenchenok.uno.core.model.StandartDeck;

import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class SeriesTest {

    private static final List<PlayerSetup> SETUPS = List.of(
            new PlayerSetup("Simple", seed -> new SimpleBot()),
            new PlayerSetup("Random1", seed -> new RandomBot(new Random(seed * 31 + 1))),
            new PlayerSetup("Random2", seed -> new RandomBot(new Random(seed * 31 + 2))));

    private static List<GameResult> series(int games, long baseSeed) {
        return SeriesRunner.run(games, baseSeed, SETUPS, StandartDeck::fullDeck);
    }

    @Test
    void seriesPlaysRequestedNumberOfGamesWithConsecutiveSeeds() {
        List<GameResult> results = series(10, 100);
        assertEquals(10, results.size());
        assertEquals(List.of(100L, 101L, 102L, 103L, 104L, 105L, 106L, 107L, 108L, 109L),
                results.stream().map(GameResult::seed).toList());
    }

    @Test
    void sameBaseSeedGivesSameResults() {
        assertEquals(series(20, 7), series(20, 7));
    }

    @Test
    void winnersAreAlwaysFromTheSetup() {
        Set<String> names = SETUPS.stream().map(PlayerSetup::name).collect(Collectors.toSet());
        assertTrue(series(30, 0).stream().allMatch(result -> names.contains(result.winner())));
    }

    @Test
    void everyGameHasPositiveLength() {
        assertTrue(series(30, 0).stream().allMatch(result -> result.moves() > 0 && result.points() >= 0));
    }

    @Test
    void nonPositiveGameCountIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> series(0, 1));
        assertThrows(IllegalArgumentException.class, () -> series(-5, 1));
    }

    @Test
    void statisticsAreComputedFromResults() {
        List<GameResult> results = List.of(
                new GameResult(1, "A", 30, 10),
                new GameResult(2, "A", 50, 20),
                new GameResult(3, "B", 10, 30));
        Statistics stats = Statistics.of(results);
        assertEquals(3, stats.games());
        assertEquals(2L, stats.wins().get("A"));
        assertEquals(1L, stats.wins().get("B"));
        assertEquals(30.0, stats.averagePoints(), 1e-9);
        assertEquals(20.0, stats.averageMoves(), 1e-9);
        assertEquals(10, stats.minMoves());
        assertEquals(30, stats.maxMoves());
        assertEquals(2.0 / 3, stats.winRate("A"), 1e-9);
        assertEquals(0.0, stats.winRate("Никто"), 1e-9);
    }

    @Test
    void emptyResultsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> Statistics.of(List.of()));
    }

    @Test
    void winsSumToNumberOfGames() {
        Statistics stats = Statistics.of(series(50, 1000));
        assertEquals(50L, stats.wins().values().stream().mapToLong(Long::longValue).sum());
        assertTrue(stats.minMoves() <= stats.averageMoves() && stats.averageMoves() <= stats.maxMoves());
    }

    @Test
    void duplicateNamesInSetupAreRejected() {
        List<PlayerSetup> twins = List.of(SETUPS.get(0), SETUPS.get(0));
        assertThrows(IllegalArgumentException.class,
                () -> SeriesRunner.playOne(1, twins, StandartDeck::fullDeck));
    }
}
