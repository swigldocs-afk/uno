package ru.vsu.cs.semenchenok.uno.core.stats;

import org.junit.jupiter.api.Test;
import ru.vsu.cs.semenchenok.uno.core.control.RandomBot;
import ru.vsu.cs.semenchenok.uno.core.control.SimpleBot;
import ru.vsu.cs.semenchenok.uno.core.model.StandartDeck;

import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.*;

class ParallelSeriesTest {

    private static final List<PlayerSetup> SETUPS = List.of(
            new PlayerSetup("Simple", seed -> new SimpleBot()),
            new PlayerSetup("Random1", seed -> new RandomBot(new Random(seed * 31 + 1))),
            new PlayerSetup("Random2", seed -> new RandomBot(new Random(seed * 31 + 2))));

    private static List<GameResult> parallel(int games, long baseSeed, int threads) {
        return ParallelSeriesRunner.run(games, baseSeed, SETUPS, StandartDeck::fullDeck, threads);
    }

    @Test
    void parallelRunGivesSameResultsAsSequentialRun() {
        List<GameResult> sequential = SeriesRunner.run(60, 500, SETUPS, StandartDeck::fullDeck);
        for (int threads : new int[]{1, 2, 4, 8}) {
            assertEquals(sequential, parallel(60, 500, threads), "threads " + threads);
        }
    }

    @Test
    void repeatedParallelRunsAreIdentical() {
        List<GameResult> first = parallel(40, 9, 4);
        for (int i = 0; i < 5; i++) {
            assertEquals(first, parallel(40, 9, 4));
        }
    }

    @Test
    void resultsAreInGameNumberOrder() {
        List<GameResult> results = parallel(30, 1000, 4);
        for (int i = 0; i < results.size(); i++) {
            assertEquals(1000L + i, results.get(i).seed());
        }
    }

    @Test
    void statisticsMatchBetweenSequentialAndParallelRuns() {
        Statistics sequential = Statistics.of(SeriesRunner.run(50, 77, SETUPS, StandartDeck::fullDeck));
        Statistics concurrent = Statistics.of(parallel(50, 77, 4));
        assertEquals(sequential, concurrent);
    }

    @Test
    void gamesReallyRunOnSeveralThreads() {
        Set<String> threadNames = ConcurrentHashMap.newKeySet();
        List<PlayerSetup> spying = List.of(
                new PlayerSetup("A", seed -> {
                    threadNames.add(Thread.currentThread().getName());
                    return new SimpleBot();
                }),
                new PlayerSetup("B", seed -> new SimpleBot()));
        ParallelSeriesRunner.run(20, 1, spying, StandartDeck::fullDeck, 4);
        assertEquals(4, threadNames.size());
    }

    @Test
    void invalidArgumentsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> parallel(0, 1, 2));
        assertThrows(IllegalArgumentException.class, () -> parallel(10, 1, 0));
    }

    @Test
    void exceptionFromAGameIsPropagatedWithItsOwnType() {
        List<PlayerSetup> twins = List.of(SETUPS.get(0), SETUPS.get(0));
        assertThrows(IllegalArgumentException.class,
                () -> ParallelSeriesRunner.run(5, 1, twins, StandartDeck::fullDeck, 2));
    }

    @Test
    void defaultThreadCountIsPositive() {
        assertTrue(ParallelSeriesRunner.defaultThreads() >= 1);
    }
}
