package ru.vsu.cs.semenchenok.uno.core.command;

import ru.vsu.cs.semenchenok.uno.core.effect.TurnEffectContext;
import ru.vsu.cs.semenchenok.uno.core.event.CardPlayed;
import ru.vsu.cs.semenchenok.uno.core.event.GameEvent;
import ru.vsu.cs.semenchenok.uno.core.event.GameFinished;
import ru.vsu.cs.semenchenok.uno.core.event.LastCardDeclared;
import ru.vsu.cs.semenchenok.uno.core.event.LastCardPenalty;
import ru.vsu.cs.semenchenok.uno.core.model.Card;
import ru.vsu.cs.semenchenok.uno.core.model.Color;
import ru.vsu.cs.semenchenok.uno.core.model.Game;
import ru.vsu.cs.semenchenok.uno.core.model.Player;
import ru.vsu.cs.semenchenok.uno.core.model.Scoring;
import ru.vsu.cs.semenchenok.uno.core.rules.IllegalMoveException;
import ru.vsu.cs.semenchenok.uno.core.rules.MoveValidator;
import ru.vsu.cs.semenchenok.uno.core.rules.PlayRules;
import ru.vsu.cs.semenchenok.uno.core.model.Challenge;
import ru.vsu.cs.semenchenok.uno.core.journal.Move;
import ru.vsu.cs.semenchenok.uno.core.journal.MoveType;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;



/**
 * Команда «сыграть карту». Все проверки выполняются до изменения состояния,
 * поэтому недопустимый ход не оставляет партию в промежуточном виде.
 */
public final class PlayCardCommand implements Command {

    /** Сколько карт берёт игрок, забывший объявить последнюю карту. */
    public static final int LAST_CARD_PENALTY = 2;

    private static final MoveValidator STANDARD = new MoveValidator(PlayRules.STANDARD);

    private final MoveValidator validator;
    private final Player player;
    private final Card card;
    private final Color chosenColor;
    private final boolean declaresLastCard;

    /**
     * @param validator        проверка допустимости хода
     * @param player           игрок
     * @param card             карта
     * @param chosenColor      выбранный цвет для дикой карты, для остальных карт {@code null}
     * @param declaresLastCard {@code true}, если игрок объявляет последнюю карту
     */
    public PlayCardCommand(MoveValidator validator, Player player, Card card,
                           Color chosenColor, boolean declaresLastCard) {
        this.validator = Objects.requireNonNull(validator, "validator");
        this.player = Objects.requireNonNull(player, "player");
        this.card = Objects.requireNonNull(card, "card");
        this.chosenColor = chosenColor;
        this.declaresLastCard = declaresLastCard;
    }

    /**
     * Команда со стандартными правилами допустимости.
     *
     * @param player           игрок
     * @param card             карта
     * @param chosenColor      выбранный цвет для дикой карты, для остальных карт {@code null}
     * @param declaresLastCard {@code true}, если игрок объявляет последнюю карту
     */
    public PlayCardCommand(Player player, Card card, Color chosenColor, boolean declaresLastCard) {
        this(STANDARD, player, card, chosenColor, declaresLastCard);
    }

    @Override
    public Move toMove() {
        return new Move(player.name(), MoveType.PLAY, card, chosenColor, declaresLastCard);
    }

    @Override
    public List<GameEvent> execute(Game game) {
        validator.requirePlayable(game, player, card);
        if (card.isWild() && (chosenColor == null || chosenColor.isWild())) {
            throw new IllegalMoveException("Для дикой карты нужно выбрать один из четырёх цветов");
        }
        if (declaresLastCard && player.hand().size() != 2) {
            throw new IllegalMoveException(
                    "Последнюю карту можно объявить, только если после хода останется одна карта");
        }

        List<GameEvent> events = new ArrayList<>();
        player.hand().remove(card);
        game.discardPile().put(card);
        if (!card.isWild()) {
            game.setActiveColor(card.color());
        }
        events.add(new CardPlayed(player.name(), card));

        TurnEffectContext context = new TurnEffectContext(game, player, chosenColor);
        card.kind().effect().apply(context);
        events.addAll(context.events());

        if (player.hand().isEmpty()) {
            int pending = game.takePendingPenalty();
            if (pending > 0) {
                game.giveCards(game.playerAt(1), pending, events);
            }
            Challenge unresolved = game.takeChallenge();
            if (unresolved != null) {
                game.giveCards(game.playerAt(1), unresolved.penalty(), events);
             }
            game.finish(player);
            events.add(new GameFinished(player.name(), Scoring.winnerPoints(game, player)));
            return events;
        }
        if (player.hand().size() == 1) {
            if (declaresLastCard) {
                events.add(new LastCardDeclared(player.name()));
            } else {
                events.add(new LastCardPenalty(player.name(), LAST_CARD_PENALTY));
                game.giveCards(player, LAST_CARD_PENALTY, events);
            }
        }
        game.advanceBy(1 + context.skips());
        return events;
    }
}