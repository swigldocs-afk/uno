package ru.vsu.cs.semenchenok.uno.core.stats;

import ru.vsu.cs.semenchenok.uno.core.model.Card;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Supplier;

/**
 * Параллельный прогон серии партий в пуле потоков. Даёт тот же результат, что и
 * {@link SeriesRunner#run}: у партии номер {@code i} зерно {@code baseSeed + i}, а итоги
 * собираются в порядке номеров, а не в порядке завершения.
 */
public final class ParallelSeriesRunner {

    private ParallelSeriesRunner() {
    }

    /**
     * @return число потоков по умолчанию: по числу доступных процессоров
     */
    public static int defaultThreads() {
        return Runtime.getRuntime().availableProcessors();
    }

    /**
     * Играет серию партий в пуле потоков.
     *
     * @param games    сколько партий, положительное число
     * @param baseSeed зерно первой партии
     * @param setups   игроки по порядку хода; фабрики контроллеров вызываются из разных потоков
     * @param deck     поставщик колоды; обязан возвращать новый список при каждом вызове
     * @param threads  размер пула, положительное число
     * @return итоги партий по порядку номеров
     * @throws IllegalArgumentException если {@code games} или {@code threads} не положительны
     *                                  (а также любое исключение, брошенное партией)
     * @throws IllegalStateException    если ожидание результатов прервано
     */
    public static List<GameResult> run(int games, long baseSeed, List<PlayerSetup> setups,
                                       Supplier<List<Card>> deck, int threads) {
        if (games <= 0) {
            throw new IllegalArgumentException("Число партий должно быть положительным: " + games);
        }
        if (threads <= 0) {
            throw new IllegalArgumentException("Число потоков должно быть положительным: " + threads);
        }
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            List<Future<GameResult>> futures = new ArrayList<>();
            for (long i = 0; i < games; i++) {
                long seed = baseSeed + i;
                futures.add(pool.submit(() -> SeriesRunner.playOne(seed, setups, deck)));
            }
            List<GameResult> results = new ArrayList<>();
            for (Future<GameResult> future : futures) {
                results.add(future.get());
            }
            return List.copyOf(results);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Прогон серии прерван", e);
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtime) {
                throw runtime;
            }
            throw new IllegalStateException("Партия завершилась с ошибкой", cause);
        } finally {
            pool.shutdownNow();
        }
    }
}
