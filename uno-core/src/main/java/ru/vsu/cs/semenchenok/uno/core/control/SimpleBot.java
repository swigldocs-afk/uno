package ru.vsu.cs.semenchenok.uno.core.control;

import ru.vsu.cs.semenchenok.uno.core.command.Command;
import ru.vsu.cs.semenchenok.uno.core.command.DrawCardCommand;
import ru.vsu.cs.semenchenok.uno.core.command.PlayCardCommand;
import ru.vsu.cs.semenchenok.uno.core.model.Card;
import ru.vsu.cs.semenchenok.uno.core.model.Color;
import ru.vsu.cs.semenchenok.uno.core.model.Game;
import ru.vsu.cs.semenchenok.uno.core.model.Player;
import ru.vsu.cs.semenchenok.uno.core.rules.MoveValidator;
import ru.vsu.cs.semenchenok.uno.core.rules.PlayRules;
import ru.vsu.cs.semenchenok.uno.core.command.ChallengeCommand;

import java.util.Comparator;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Простой бот: играет первую подходящую карту, дикие приберегает напоследок,
 * цвет выбирает по самому частому в руке, последнюю карту всегда объявляет.
 * Случайность не использует, поэтому его поведение полностью определяется состоянием партии.
 */
public final class SimpleBot implements PlayerController {

    private final MoveValidator validator;

    public SimpleBot() {
        this(new MoveValidator(PlayRules.STANDARD));
    }

    /**
     * @param validator проверка допустимости хода
     */
    public SimpleBot(MoveValidator validator) {
        this.validator = Objects.requireNonNull(validator, "validator");
    }

    @Override
    public Command chooseMove(Game game, Player player) {
        if (game.pendingChallenge() != null) {
            return ChallengeCommand.decline(player);
        }
        Optional<Card> choice = validator.playableCards(game, player.hand()).stream()
                .min(Comparator.comparing(Card::isWild));
        if (choice.isEmpty()) {
            return new DrawCardCommand(validator, player);
        }
        Card card = choice.get();
        Color color = card.isWild() ? favoriteColor(game, player) : null;
        boolean declaresLast = player.hand().size() == 2;
        return new PlayCardCommand(validator, player, card, color, declaresLast);
    }

    /** Самый частый цвет среди обычных карт руки; при равенстве берётся первый по порядку в Color. */
    private static Color favoriteColor(Game game, Player player) {
        Map<Color, Long> counts = player.hand().cards().stream()
                .filter(card -> !card.isWild())
                .collect(Collectors.groupingBy(Card::color, Collectors.counting()));
        Comparator<Map.Entry<Color, Long>> byCount = Map.Entry.comparingByValue();
        return counts.entrySet().stream()
                .max(byCount.thenComparingInt(entry -> -entry.getKey().ordinal()))
                .map(Map.Entry::getKey)
                .orElse(game.activeColor());
    }
}