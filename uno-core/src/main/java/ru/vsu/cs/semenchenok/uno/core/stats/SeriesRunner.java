package ru.vsu.cs.semenchenok.uno.core.stats;

import ru.vsu.cs.semenchenok.uno.core.control.GameRunner;
import ru.vsu.cs.semenchenok.uno.core.control.PlayerController;
import ru.vsu.cs.semenchenok.uno.core.model.Card;
import ru.vsu.cs.semenchenok.uno.core.model.Game;
import ru.vsu.cs.semenchenok.uno.core.model.Player;
import ru.vsu.cs.semenchenok.uno.core.model.Scoring;
import ru.vsu.cs.semenchenok.uno.core.random.SeededRandom;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.LongStream;

/**
 * Прогон одной партии и серии партий. Консоль не использует.
 */
public final class SeriesRunner {

    private SeriesRunner() {
    }

    /**
     * Играет одну партию до конца.
     *
     * @param seed   зерно партии
     * @param setups игроки по порядку хода
     * @param deck   поставщик новой колоды (у каждой партии своя)
     * @return итог партии
     */
    public static GameResult playOne(long seed, List<PlayerSetup> setups, Supplier<List<Card>> deck) {
        List<Player> players = setups.stream().map(setup -> new Player(setup.name())).toList();
        Map<Player, PlayerController> controllers = new LinkedHashMap<>();
        for (int i = 0; i < players.size(); i++) {
            controllers.put(players.get(i), setups.get(i).controller().apply(seed));
        }
        Game game = new Game(players, deck.get(), new SeededRandom(seed));
        GameRunner runner = new GameRunner(game, controllers, event -> { });
        runner.run();
        Player winner = game.winner();
        return new GameResult(seed, winner.name(), Scoring.winnerPoints(game, winner), runner.moves().size());
    }

    /**
     * Играет серию партий по очереди. Партия номер {@code i} идёт с зерном {@code baseSeed + i}.
     *
     * @param games    сколько партий, положительное число
     * @param baseSeed зерно первой партии
     * @param setups   игроки по порядку хода
     * @param deck     поставщик новой колоды
     * @return итоги партий по порядку
     * @throws IllegalArgumentException если {@code games} не положительно
     */
    public static List<GameResult> run(int games, long baseSeed, List<PlayerSetup> setups,
                                       Supplier<List<Card>> deck) {
        if (games <= 0) {
            throw new IllegalArgumentException("Число партий должно быть положительным: " + games);
        }
        return LongStream.range(0, games)
                .mapToObj(i -> playOne(baseSeed + i, setups, deck))
                .toList();
    }
}
