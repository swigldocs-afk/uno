package ru.vsu.cs.semenchenok.uno.cli;

import ru.vsu.cs.semenchenok.uno.core.control.GameRunner;
import ru.vsu.cs.semenchenok.uno.core.control.PlayerController;
import ru.vsu.cs.semenchenok.uno.core.control.RandomBot;
import ru.vsu.cs.semenchenok.uno.core.control.SimpleBot;
import ru.vsu.cs.semenchenok.uno.core.extra.SwapHandsCard;
import ru.vsu.cs.semenchenok.uno.core.journal.GameJournal;
import ru.vsu.cs.semenchenok.uno.core.journal.Replay;
import ru.vsu.cs.semenchenok.uno.core.json.GameJson;
import ru.vsu.cs.semenchenok.uno.core.json.KindRegistry;
import ru.vsu.cs.semenchenok.uno.core.model.Card;
import ru.vsu.cs.semenchenok.uno.core.model.Game;
import ru.vsu.cs.semenchenok.uno.core.model.Player;
import ru.vsu.cs.semenchenok.uno.core.model.Scoring;
import ru.vsu.cs.semenchenok.uno.core.model.StandartDeck;
import ru.vsu.cs.semenchenok.uno.core.random.SeededRandom;
import ru.vsu.cs.semenchenok.uno.core.stats.GameResult;
import ru.vsu.cs.semenchenok.uno.core.stats.ParallelSeriesRunner;
import ru.vsu.cs.semenchenok.uno.core.stats.PlayerSetup;
import ru.vsu.cs.semenchenok.uno.core.stats.SeriesRunner;
import ru.vsu.cs.semenchenok.uno.core.stats.Statistics;

import java.io.BufferedReader;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * Режимы консольного приложения. Вся работа идёт через переданный {@link PrintStream},
 * поэтому режимы можно проверять тестами.
 */
public final class Commands {

    private static final int PLAYERS = 4;

    private static final GameJson JSON =
            new GameJson(KindRegistry.standard().register(SwapHandsCard.KIND));

    private Commands() {
    }

    /**
     * @return новая колода: 108 стандартных карт и по одной «обмену руками» каждого цвета
     */
    public static List<Card> newDeck() {
        List<Card> deck = new ArrayList<>(StandartDeck.fullDeck());
        deck.addAll(SwapHandsCard.cards(1));
        return deck;
    }

    /**
     * Играет партию из четырёх игроков и сохраняет журнал.
     *
     * @param seed        зерно партии
     * @param human       {@code true}, если первым играет человек
     * @param in          ввод человека (нужен только при {@code human})
     * @param out         вывод
     * @param journalFile куда сохранить журнал
     */
    public static void play(long seed, boolean human, BufferedReader in, PrintStream out, Path journalFile) {
        out.println("Зерно: " + seed);
        List<Player> players = new ArrayList<>();
        Map<Player, PlayerController> controllers = new LinkedHashMap<>();
        if (human) {
            Player you = new Player("Вы");
            players.add(you);
            controllers.put(you, new HumanController(in, out));
        }
        int botNumber = 1;
        while (players.size() < PLAYERS) {
            Player bot = new Player("Бот" + botNumber++);
            players.add(bot);
            controllers.put(bot, new SimpleBot());
        }
        List<Card> deck = newDeck();
        Game game = new Game(players, deck, new SeededRandom(seed));
        GameRunner runner = new GameRunner(game, controllers, EventPrinter.printingTo(out));
        runner.run();
        printScores(game, out);
        GameJournal journal = new GameJournal(
                seed, players.stream().map(Player::name).toList(), deck, runner.moves());
        JSON.saveJournal(journal, journalFile);
        out.println("Журнал партии сохранён: " + journalFile);
    }

    /**
     * Повторяет партию из журнала и печатает события.
     *
     * @param journalFile файл журнала
     * @param moves       сколько первых ходов повторить; {@code null} значит все
     * @param out         вывод
     */
    public static void replay(Path journalFile, Integer moves, PrintStream out) {
        GameJournal journal = JSON.loadJournal(journalFile);
        int count = moves == null ? journal.moves().size() : moves;
        Replay.Result result = Replay.replay(journal, count);
        result.events().forEach(EventPrinter.printingTo(out));
        reportState(result.game(), out);
    }

    /**
     * Повторяет начало партии из журнала и сохраняет состояние в JSON.
     *
     * @param journalFile  файл журнала
     * @param moves        сколько ходов повторить
     * @param snapshotFile куда сохранить состояние
     * @param out          вывод
     */
    public static void snapshot(Path journalFile, int moves, Path snapshotFile, PrintStream out) {
        GameJournal journal = JSON.loadJournal(journalFile);
        Game game = Replay.replay(journal, moves).game();
        JSON.saveGame(game, snapshotFile);
        out.println("Состояние после " + moves + " ходов сохранено: " + snapshotFile);
    }

    /**
     * Загружает сохранённое состояние и доигрывает партию простыми ботами.
     *
     * @param snapshotFile файл состояния
     * @param out          вывод
     */
    public static void resume(Path snapshotFile, PrintStream out) {
        Game game = JSON.loadGame(snapshotFile);
        if (game.isFinished()) {
            out.println("Партия уже окончена, победил " + game.winner().name());
            return;
        }
        out.println("Партия загружена, ходит " + game.currentPlayer().name());
        Map<Player, PlayerController> controllers = new LinkedHashMap<>();
        game.players().forEach(player -> controllers.put(player, new SimpleBot()));
        new GameRunner(game, controllers, EventPrinter.printingTo(out)).run();
        printScores(game, out);
    }

    /**
     * Играет серию партий ботов и печатает таблицу статистики.
     *
     * @param games    сколько партий
     * @param baseSeed зерно первой партии
     * @param threads  число потоков; 1 и меньше значит последовательный прогон
     * @param out      вывод
     */
    public static void tournament(int games, long baseSeed, int threads, PrintStream out) {
        List<PlayerSetup> setups = List.of(
                new PlayerSetup("Simple", seed -> new SimpleBot()),
                new PlayerSetup("Random1", seed -> new RandomBot(new Random(seed * 31 + 1))),
                new PlayerSetup("Random2", seed -> new RandomBot(new Random(seed * 31 + 2))),
                new PlayerSetup("Random3", seed -> new RandomBot(new Random(seed * 31 + 3))));
        List<GameResult> results = threads <= 1
                ? SeriesRunner.run(games, baseSeed, setups, Commands::newDeck)
                : ParallelSeriesRunner.run(games, baseSeed, setups, Commands::newDeck, threads);
        Statistics stats = Statistics.of(results);
        out.println("Партий: " + stats.games() + ", зерно первой: " + baseSeed);
        out.printf(Locale.ROOT, "%-10s %8s %8s%n", "Игрок", "Победы", "Доля");
        for (PlayerSetup setup : setups) {
            out.printf(Locale.ROOT, "%-10s %8d %7.1f%%%n", setup.name(),
                    stats.wins().getOrDefault(setup.name(), 0L), stats.winRate(setup.name()) * 100);
        }
        out.printf(Locale.ROOT, "Средние очки победителя: %.1f%n", stats.averagePoints());
        out.printf(Locale.ROOT, "Длина партии, ходов: среднее %.1f, мин %d, макс %d%n",
                stats.averageMoves(), stats.minMoves(), stats.maxMoves());
    }

    private static void reportState(Game game, PrintStream out) {
        if (game.isFinished()) {
            printScores(game, out);
        } else {
            out.println("Партия не окончена, ходит " + game.currentPlayer().name());
        }
    }

    private static void printScores(Game game, PrintStream out) {
        out.println("Очки в руках в конце партии:");
        Scoring.handPoints(game).forEach((name, points) -> out.println("  " + name + ": " + points));
    }
}
