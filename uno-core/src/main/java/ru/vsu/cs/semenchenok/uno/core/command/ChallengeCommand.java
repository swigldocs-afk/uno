package ru.vsu.cs.semenchenok.uno.core.command;

import ru.vsu.cs.semenchenok.uno.core.event.ChallengeDeclined;
import ru.vsu.cs.semenchenok.uno.core.event.ChallengeResolved;
import ru.vsu.cs.semenchenok.uno.core.event.GameEvent;
import ru.vsu.cs.semenchenok.uno.core.model.Challenge;
import ru.vsu.cs.semenchenok.uno.core.model.Game;
import ru.vsu.cs.semenchenok.uno.core.model.Player;
import ru.vsu.cs.semenchenok.uno.core.rules.MoveValidator;
import ru.vsu.cs.semenchenok.uno.core.rules.PlayRules;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import ru.vsu.cs.semenchenok.uno.core.journal.Move;
import ru.vsu.cs.semenchenok.uno.core.journal.MoveType;
/**
 * Решение игрока по сыгранной «+4»: принять штраф или оспорить карту.
 * <ul>
 *   <li>принял: берёт штраф и теряет ход;</li>
 *   <li>оспорил и у сыгравшего был прежний цвет: штраф берёт сыгравший, оспаривающий ходит;</li>
 *   <li>оспорил зря: берёт штраф и ещё {@value #WRONG_CHALLENGE_EXTRA} карты и теряет ход.</li>
 * </ul>
 */
public final class ChallengeCommand implements Command {

    /** Добавка к штрафу за неверное оспаривание. */
    public static final int WRONG_CHALLENGE_EXTRA = 2;

    private static final MoveValidator STANDARD = new MoveValidator(PlayRules.STANDARD);

    private final Player player;
    private final boolean challenging;

    private ChallengeCommand(Player player, boolean challenging) {
        this.player = Objects.requireNonNull(player, "player");
        this.challenging = challenging;
    }

    @Override
    public Move toMove() {
        return new Move(player.name(), challenging ? MoveType.CHALLENGE : MoveType.DECLINE, null, null, false);
    }
    /**
     * @param player игрок, который оспаривает
     * @return команда «оспорить»
     */
    public static ChallengeCommand challenge(Player player) {
        return new ChallengeCommand(player, true);
    }

    /**
     * @param player игрок, который принимает штраф
     * @return команда «не оспаривать»
     */
    public static ChallengeCommand decline(Player player) {
        return new ChallengeCommand(player, false);
    }

    @Override
    public List<GameEvent> execute(Game game) {
        STANDARD.requireChallengeTurn(game, player);
        Challenge pending = game.takeChallenge();
        List<GameEvent> events = new ArrayList<>();
        if (!challenging) {
            events.add(new ChallengeDeclined(player.name()));
            game.giveCards(player, pending.penalty(), events);
            game.advance();
            return events;
        }
        boolean guilty = pending.hadPreviousColor();
        events.add(new ChallengeResolved(player.name(), pending.player().name(), pending.hand(), guilty));
        if (guilty) {
            game.giveCards(pending.player(), pending.penalty(), events);
        } else {
            game.giveCards(player, pending.penalty() + WRONG_CHALLENGE_EXTRA, events);
            game.advance();
        }
        return events;
    }
}