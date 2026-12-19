package ru.vsu.cs.semenchenok.uno.core.control;

import ru.vsu.cs.semenchenok.uno.core.command.ChallengeCommand;
import ru.vsu.cs.semenchenok.uno.core.command.Command;
import ru.vsu.cs.semenchenok.uno.core.command.DrawCardCommand;
import ru.vsu.cs.semenchenok.uno.core.command.PlayCardCommand;
import ru.vsu.cs.semenchenok.uno.core.model.Card;
import ru.vsu.cs.semenchenok.uno.core.model.Color;
import ru.vsu.cs.semenchenok.uno.core.model.Game;
import ru.vsu.cs.semenchenok.uno.core.model.Player;
import ru.vsu.cs.semenchenok.uno.core.rules.MoveValidator;
import ru.vsu.cs.semenchenok.uno.core.rules.PlayRules;

import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Случайный бот: играет случайную допустимую карту, цвет для дикой выбирает случайно,
 * «+4» оспаривает с вероятностью {@value #CHALLENGE_PROBABILITY}, последнюю карту объявляет всегда.
 * <p>
 * Генератор у бота свой, а не {@code game.random()}: иначе обращения бота сдвигали бы генератор партии,
 * а при повторе из журнала (где бота нет) перетасовка сброса дала бы другой результат.
 */
public final class RandomBot implements PlayerController {

    /** Вероятность оспорить «+4». */
    public static final double CHALLENGE_PROBABILITY = 0.3;

    private final MoveValidator validator;
    private final Random random;

    /**
     * @param random собственный генератор бота (не генератор партии)
     */
    public RandomBot(Random random) {
        this(new MoveValidator(PlayRules.STANDARD), random);
    }

    /**
     * @param validator проверка допустимости хода
     * @param random    собственный генератор бота
     */
    public RandomBot(MoveValidator validator, Random random) {
        this.validator = Objects.requireNonNull(validator, "validator");
        this.random = Objects.requireNonNull(random, "random");
    }

    @Override
    public Command chooseMove(Game game, Player player) {
        if (game.pendingChallenge() != null) {
            return random.nextDouble() < CHALLENGE_PROBABILITY
                    ? ChallengeCommand.challenge(player)
                    : ChallengeCommand.decline(player);
        }
        List<Card> playable = validator.playableCards(game, player.hand());
        if (playable.isEmpty()) {
            return new DrawCardCommand(validator, player);
        }
        Card card = playable.get(random.nextInt(playable.size()));
        List<Color> colors = Color.regularColors();
        Color color = card.isWild() ? colors.get(random.nextInt(colors.size())) : null;
        boolean declaresLast = player.hand().size() == 2;
        return new PlayCardCommand(validator, player, card, color, declaresLast);
    }
}
