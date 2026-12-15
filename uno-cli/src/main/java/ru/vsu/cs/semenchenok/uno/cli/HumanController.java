package ru.vsu.cs.semenchenok.uno.cli;

import ru.vsu.cs.semenchenok.uno.core.command.Command;
import ru.vsu.cs.semenchenok.uno.core.command.DrawCardCommand;
import ru.vsu.cs.semenchenok.uno.core.command.PlayCardCommand;
import ru.vsu.cs.semenchenok.uno.core.control.PlayerController;
import ru.vsu.cs.semenchenok.uno.core.model.Card;
import ru.vsu.cs.semenchenok.uno.core.model.Color;
import ru.vsu.cs.semenchenok.uno.core.model.Game;
import ru.vsu.cs.semenchenok.uno.core.model.Player;
import ru.vsu.cs.semenchenok.uno.core.rules.MoveValidator;
import ru.vsu.cs.semenchenok.uno.core.rules.PlayRules;
import ru.vsu.cs.semenchenok.uno.core.command.ChallengeCommand;
import ru.vsu.cs.semenchenok.uno.core.model.Challenge;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Игрок-человек за консолью. Подсказывает, какие карты можно сыграть, и повторяет вопрос
 * при неверном вводе, поэтому недопустимых команд в партию не передаёт.
 */
public final class HumanController implements PlayerController {

    private final MoveValidator validator = new MoveValidator(PlayRules.STANDARD);
    private final BufferedReader in;
    private final PrintStream out;

    public HumanController(BufferedReader in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    @Override
    public Command chooseMove(Game game, Player player) {
        if (game.pendingChallenge() != null) {
            return askChallenge(game, player);
        }
        out.println();
        out.println("Ваш ход, " + player.name() + ". На сбросе: " + Texts.card(game.topCard())
                + ", активный цвет: " + Texts.color(game.activeColor()));
        out.println("Карт у других: " + game.players().stream()
                .filter(other -> other != player)
                .map(other -> other.name() + " (" + other.hand().size() + ")")
                .collect(Collectors.joining(", ")));

        List<Card> hand = player.hand().cards();
        List<Card> playable = validator.playableCards(game, player.hand());
        for (int i = 0; i < hand.size(); i++) {
            Card card = hand.get(i);
            out.println((i + 1) + ") " + Texts.card(card) + (playable.contains(card) ? "" : "  (нельзя)"));
        }

        if (playable.isEmpty()) {
            out.println("Подходящих карт нет. Нажмите Enter, чтобы взять карту.");
            readLine();
            return new DrawCardCommand(validator, player);
        }
        Card card = askCard(hand, playable);
        Color color = card.isWild() ? askColor() : null;
        boolean declaresLast = hand.size() == 2 && askYesNo("Объявить последнюю карту? (д/н): ");
        return new PlayCardCommand(validator, player, card, color, declaresLast);
    }

    private Card askCard(List<Card> hand, List<Card> playable) {
        while (true) {
            out.print("Номер карты: ");
            out.flush();
            try {
                int number = Integer.parseInt(readLine());
                if (number >= 1 && number <= hand.size() && playable.contains(hand.get(number - 1))) {
                    return hand.get(number - 1);
                }
            } catch (NumberFormatException ignored) {
                // повторим вопрос
            }
            out.println("Так сыграть нельзя, выберите карту без пометки «нельзя».");
        }
    }

    private Color askColor() {
        List<Color> colors = Color.regularColors();
        while (true) {
            StringBuilder prompt = new StringBuilder("Цвет:");
            for (int i = 0; i < colors.size(); i++) {
                prompt.append(' ').append(i + 1).append(") ").append(Texts.color(colors.get(i)));
            }
            out.print(prompt + " : ");
            out.flush();
            try {
                int number = Integer.parseInt(readLine());
                if (number >= 1 && number <= colors.size()) {
                    return colors.get(number - 1);
                }
            } catch (NumberFormatException ignored) {
                // повторим вопрос
            }
            out.println("Введите число от 1 до " + colors.size() + ".");
        }
    }

    private Command askChallenge(Game game, Player player) {
        Challenge challenge = game.pendingChallenge();
        out.println();
        out.println(challenge.player().name() + " сыграл «+4», цвет: " + Texts.color(game.activeColor())
                + ". Вам грозит взять карт: " + challenge.penalty());
        boolean challenging = askYesNo(
                "Оспорить? Если у него был прежний цвет, карты берёт он, иначе вы берёте на 2 больше (д/н): ");
        return challenging ? ChallengeCommand.challenge(player) : ChallengeCommand.decline(player);
    }

    private boolean askYesNo(String question) {
        out.print(question);
        out.flush();
        String answer = readLine().toLowerCase();
        return answer.equals("д") || answer.equals("да") || answer.equals("y");
    }

    private String readLine() {
        try {
            String line = in.readLine();
            if (line == null) {
                throw new IllegalStateException("Ввод закончился");
            }
            return line.trim();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}