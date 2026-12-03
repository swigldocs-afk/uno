package ru.vsu.cs.semenchenok.uno.cli;

import ru.vsu.cs.semenchenok.uno.core.control.GameRunner;
import ru.vsu.cs.semenchenok.uno.core.control.PlayerController;
import ru.vsu.cs.semenchenok.uno.core.control.SimpleBot;
import ru.vsu.cs.semenchenok.uno.core.model.Game;
import ru.vsu.cs.semenchenok.uno.core.model.Player;
import ru.vsu.cs.semenchenok.uno.core.model.Scoring;
import ru.vsu.cs.semenchenok.uno.core.model.StandartDeck;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Консольное приложение. Запуск: {@code Main [зерно] [human]}.
 * Без аргументов играют четыре бота с зерном 42. Слово {@code human} сажает за стол человека.
 */
public final class Main {

    private static final int PLAYERS = 4;

    private Main() {
    }

    public static void main(String[] args) {
        long seed = args.length > 0 ? Long.parseLong(args[0]) : 42L;
        boolean human = args.length > 1 && args[1].equalsIgnoreCase("human");
        System.out.println("Зерно: " + seed);

        List<Player> players = new ArrayList<>();
        Map<Player, PlayerController> controllers = new LinkedHashMap<>();
        if (human) {
            Player you = new Player("Вы");
            players.add(you);
            controllers.put(you, new HumanController(
                    new BufferedReader(new InputStreamReader(System.in)), System.out));
        }
        int botNumber = 1;
        while (players.size() < PLAYERS) {
            Player bot = new Player("Бот" + botNumber++);
            players.add(bot);
            controllers.put(bot, new SimpleBot());
        }

        Game game = new Game(players, StandartDeck.fullDeck(), new Random(seed));
        new GameRunner(game, controllers, EventPrinter.printingTo(System.out)).run();

        System.out.println("Очки в руках в конце партии:");
        Scoring.handPoints(game).forEach((name, points) -> System.out.println("  " + name + ": " + points));
    }
}