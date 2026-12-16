package ru.vsu.cs.semenchenok.uno.core.effect;

import ru.vsu.cs.semenchenok.uno.core.event.ColorChosen;
import ru.vsu.cs.semenchenok.uno.core.event.DirectionReversed;
import ru.vsu.cs.semenchenok.uno.core.event.GameEvent;
import ru.vsu.cs.semenchenok.uno.core.event.PlayerSkipped;
import ru.vsu.cs.semenchenok.uno.core.model.Color;
import ru.vsu.cs.semenchenok.uno.core.model.Game;
import ru.vsu.cs.semenchenok.uno.core.model.Player;
import ru.vsu.cs.semenchenok.uno.core.rules.IllegalMoveException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import ru.vsu.cs.semenchenok.uno.core.event.PenaltyStacked;
import ru.vsu.cs.semenchenok.uno.core.event.ChallengeOffered;
import ru.vsu.cs.semenchenok.uno.core.model.Challenge;

/**
 * Контекст эффекта для одного розыгрыша карты. Меняет состояние партии, собирает события
 * и считает, сколько игроков надо пропустить. Ход сам не передаёт: это делает команда
 * после применения эффекта, сдвигая ход на {@code 1 + skips()}.
 * <p>
 * Контекст создаётся на один розыгрыш и повторно не используется.
 */
public final class TurnEffectContext implements EffectContext {

    private final Game game;
    private final Player player;
    private final Color chosenColor;
    private final List<GameEvent> events = new ArrayList<>();
    private int skips;
    private final Color previousColor;

    /**
     * @param game        партия
     * @param player      игрок, который сыграл карту
     * @param chosenColor цвет, выбранный игроком; {@code null}, если карта не дикая
     */
    public TurnEffectContext(Game game, Player player, Color chosenColor) {
        this.game = Objects.requireNonNull(game, "game");
        this.player = Objects.requireNonNull(player, "player");
        this.chosenColor = chosenColor;
        this.previousColor = game.activeColor();
    }

    @Override
    public Player player() {
        return player;
    }

    @Override
    public void skipNext() {
        Player skipped = game.playerAt(skips + 1);
        skips++;
        events.add(new PlayerSkipped(skipped.name()));
    }

    @Override
    public void reverseDirection() {
        game.reverseDirection();
        events.add(new DirectionReversed(game.direction()));
        if (game.players().size() == 2) {
            skipNext();
        }
    }

    @Override
    public void forceDraw(int count) {
        Player victim = game.playerAt(skips + 1);
        game.giveCards(victim, count, events);
        skipNext();
    }

    @Override
    public void chooseColor() {
        if (chosenColor == null || chosenColor.isWild()) {
            throw new IllegalMoveException("Для дикой карты нужно выбрать один из четырёх цветов");
        }
        game.setActiveColor(chosenColor);
        events.add(new ColorChosen(player.name(), chosenColor));
    }

    @Override
    public void emit(GameEvent event) {
        events.add(Objects.requireNonNull(event, "event"));
    }

    @Override
    public void stackPenalty(int count) {
        int total = game.addPendingPenalty(count);
        events.add(new PenaltyStacked(game.playerAt(skips + 1).name(), total));
    }

    @Override
    public void offerChallenge(int penalty) {
        game.openChallenge(new Challenge(player, previousColor, List.copyOf(player.hand().cards()), penalty));
        events.add(new ChallengeOffered(game.playerAt(skips + 1).name(), player.name(), penalty));
    }

    /**
     * @return сколько игроков надо пропустить после следующего
     */
    public int skips() {
        return skips;
    }

    @Override
    public Game game() {
        return game;
    }

    /**
     * @return события, накопленные эффектом (неизменяемый вид)
     */
    public List<GameEvent> events() {
        return Collections.unmodifiableList(events);
    }
}