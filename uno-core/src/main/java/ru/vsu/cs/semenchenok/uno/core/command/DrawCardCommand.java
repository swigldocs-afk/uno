package ru.vsu.cs.semenchenok.uno.core.command;

import ru.vsu.cs.semenchenok.uno.core.event.GameEvent;
import ru.vsu.cs.semenchenok.uno.core.event.TurnPassed;
import ru.vsu.cs.semenchenok.uno.core.model.Game;
import ru.vsu.cs.semenchenok.uno.core.model.Player;
import ru.vsu.cs.semenchenok.uno.core.rules.IllegalMoveException;
import ru.vsu.cs.semenchenok.uno.core.rules.MoveValidator;
import ru.vsu.cs.semenchenok.uno.core.rules.PlayRules;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Команда «нет хода, беру карту». Разрешена только игроку без подходящих карт:
 * он берёт одну карту, и ход переходит дальше. Если карт нет ни в колоде, ни в сбросе,
 * игрок просто пропускает ход.
 */
public final class DrawCardCommand implements Command {

    private static final MoveValidator STANDARD = new MoveValidator(PlayRules.STANDARD);

    private final MoveValidator validator;
    private final Player player;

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
        game.giveCards(player, 1, events);
        events.add(new TurnPassed(player.name()));
        game.advance();
        return events;
    }
}