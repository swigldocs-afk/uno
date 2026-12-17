package ru.vsu.cs.semenchenok.uno.core.command;

import ru.vsu.cs.semenchenok.uno.core.event.GameEvent;
import ru.vsu.cs.semenchenok.uno.core.event.TurnPassed;
import ru.vsu.cs.semenchenok.uno.core.model.Game;
import ru.vsu.cs.semenchenok.uno.core.model.Player;
import ru.vsu.cs.semenchenok.uno.core.rules.IllegalMoveException;
import ru.vsu.cs.semenchenok.uno.core.rules.MoveValidator;
import ru.vsu.cs.semenchenok.uno.core.rules.PlayRules;
import ru.vsu.cs.semenchenok.uno.core.journal.Move;
import ru.vsu.cs.semenchenok.uno.core.journal.MoveType;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Команда «нет хода, беру карту». Разрешена только игроку без подходящих карт.
 * Без штрафа он берёт одну карту, при накопленном штрафе берёт весь штраф. После этого
 * ход переходит дальше. Если карт нет ни в колоде, ни в сбросе, игрок просто теряет ход.
 */
public final class DrawCardCommand implements Command {

    private static final MoveValidator STANDARD = new MoveValidator(PlayRules.STANDARD);

    private final MoveValidator validator;
    private final Player player;

    @Override
    public Move toMove() {
        return new Move(player.name(), MoveType.DRAW, null, null, false);
    }
    /**
     * @param validator проверка допустимости хода
     * @param player    игрок
     */
    public DrawCardCommand(MoveValidator validator, Player player) {
        this.validator = Objects.requireNonNull(validator, "validator");
        this.player = Objects.requireNonNull(player, "player");
    }

    /**
     * Команда со стандартными правилами допустимости.
     *
     * @param player игрок
     */
    public DrawCardCommand(Player player) {
        this(STANDARD, player);
    }

    @Override
    public List<GameEvent> execute(Game game) {
        validator.requireTurn(game, player);
        if (!validator.playableCards(game, player.hand()).isEmpty()) {
            throw new IllegalMoveException("У игрока " + player.name() + " есть карта для хода, брать нельзя");
        }
        List<GameEvent> events = new ArrayList<>();
        int penalty = game.takePendingPenalty();
        game.giveCards(player, penalty > 0 ? penalty : 1, events);
        events.add(new TurnPassed(player.name()));
        game.advance();
        return events;
    }
}