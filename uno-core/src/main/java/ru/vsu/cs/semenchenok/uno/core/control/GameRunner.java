package ru.vsu.cs.semenchenok.uno.core.control;

import ru.vsu.cs.semenchenok.uno.core.command.Command;
import ru.vsu.cs.semenchenok.uno.core.event.GameEvent;
import ru.vsu.cs.semenchenok.uno.core.model.Game;
import ru.vsu.cs.semenchenok.uno.core.model.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import ru.vsu.cs.semenchenok.uno.core.journal.Move;
/**
 * Прогоняет партию до конца: спрашивает у контроллера текущего игрока команду, выполняет её
 * и передаёт события слушателю (паттерн «Наблюдатель»). Сам ничего не печатает.
 */
public final class GameRunner {

    /** Предохранитель от бесконечной партии. */
    public static final int MAX_TURNS = 10_000;

    private final Game game;
    private final Map<Player, PlayerController> controllers;
    private final Consumer<GameEvent> listener;
    private final List<Move> moves = new ArrayList<>();

    /**
     * @param game        партия (начатая или нет)
     * @param controllers контроллер каждого игрока партии
     * @param listener    получатель событий, например вывод в консоль
     * @throws IllegalArgumentException если у кого-то из игроков нет контроллера
     */
    public GameRunner(Game game, Map<Player, PlayerController> controllers, Consumer<GameEvent> listener) {
        this.game = Objects.requireNonNull(game, "game");
        this.listener = Objects.requireNonNull(listener, "listener");
        this.controllers = Map.copyOf(Objects.requireNonNull(controllers, "controllers"));
        for (Player player : game.players()) {
            if (!this.controllers.containsKey(player)) {
                throw new IllegalArgumentException("Нет контроллера для игрока " + player.name());
            }
        }
    }

    /**
     * Играет до победы.
     *
     * @return все события партии по порядку
     * @throws IllegalStateException если партия не завершилась за {@link #MAX_TURNS} ходов
     */
    public List<GameEvent> run() {
        List<GameEvent> all = new ArrayList<>();
        if (!game.isStarted()) {
            publish(game.start(), all);
        }
        int turns = 0;
        while (!game.isFinished()) {
            if (++turns > MAX_TURNS) {
                throw new IllegalStateException("Партия не завершилась за " + MAX_TURNS + " ходов");
            }
            Player current = game.currentPlayer();
            Command command = controllers.get(current).chooseMove(game, current);
            List<GameEvent> events = command.execute(game);
            moves.add(command.toMove());
            publish(events, all);
        }
        return List.copyOf(all);
    }

    /**
     * @return успешно выполненные ходы по порядку (для журнала партии)
     */
    public List<Move> moves() {
        return List.copyOf(moves);
    }


    private void publish(List<GameEvent> events, List<GameEvent> all) {
        for (GameEvent event : events) {
            all.add(event);
            listener.accept(event);
        }
    }
}