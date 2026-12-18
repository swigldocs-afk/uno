package ru.vsu.cs.semenchenok.uno.core.journal;

import ru.vsu.cs.semenchenok.uno.core.command.ChallengeCommand;
import ru.vsu.cs.semenchenok.uno.core.command.Command;
import ru.vsu.cs.semenchenok.uno.core.command.DrawCardCommand;
import ru.vsu.cs.semenchenok.uno.core.command.PlayCardCommand;
import ru.vsu.cs.semenchenok.uno.core.event.GameEvent;
import ru.vsu.cs.semenchenok.uno.core.model.Game;
import ru.vsu.cs.semenchenok.uno.core.model.Player;

import java.util.ArrayList;
import java.util.List;
import ru.vsu.cs.semenchenok.uno.core.random.SeededRandom;

/**
 * Повтор партии из журнала: создаёт партию с тем же зерном и колодой и выполняет ходы по порядку.
 * Случайности берутся только из зерна, поэтому позиция получается та же, что и в оригинале.
 */
public final class Replay {

    /**
     * Результат повтора.
     *
     * @param game   партия в позиции после последнего повторённого хода
     * @param events все события с начала партии
     */
    public record Result(Game game, List<GameEvent> events) {
    }

    private Replay() {
    }

    /**
     * @param journal журнал партии
     * @return партия после всех ходов журнала
     * @throws ru.vsu.cs.semenchenok.uno.core.rules.IllegalMoveException если ход журнала недопустим
     */
    public static Result replay(GameJournal journal) {
        return replay(journal, journal.moves().size());
    }

    /**
     * Повторяет только начало партии.
     *
     * @param journal   журнал партии
     * @param moveCount сколько первых ходов повторить, от 0 до числа ходов в журнале
     * @return партия после указанного числа ходов
     * @throws IllegalArgumentException если {@code moveCount} вне диапазона или в журнале неизвестный игрок
     * @throws ru.vsu.cs.semenchenok.uno.core.rules.IllegalMoveException если ход журнала недопустим
     */
    public static Result replay(GameJournal journal, int moveCount) {
        if (moveCount < 0 || moveCount > journal.moves().size()) {
            throw new IllegalArgumentException("Число ходов вне диапазона: " + moveCount);
        }
        List<Player> players = journal.playerNames().stream().map(Player::new).toList();
        Game game = new Game(players, journal.deck(), new SeededRandom(journal.seed()));
        List<GameEvent> events = new ArrayList<>(game.start());
        for (Move move : journal.moves().subList(0, moveCount)) {
            events.addAll(toCommand(game, move).execute(game));
        }
        return new Result(game, List.copyOf(events));
    }

    private static Command toCommand(Game game, Move move) {
        Player player = game.players().stream()
                .filter(candidate -> candidate.name().equals(move.player()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("В журнале неизвестный игрок: " + move.player()));
        return switch (move.type()) {
            case PLAY -> new PlayCardCommand(player, move.card(), move.chosenColor(), move.declaresLastCard());
            case DRAW -> new DrawCardCommand(player);
            case CHALLENGE -> ChallengeCommand.challenge(player);
            case DECLINE -> ChallengeCommand.decline(player);
        };
    }
}