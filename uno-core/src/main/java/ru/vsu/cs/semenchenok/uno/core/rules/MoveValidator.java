package ru.vsu.cs.semenchenok.uno.core.rules;

import ru.vsu.cs.semenchenok.uno.core.model.Card;
import ru.vsu.cs.semenchenok.uno.core.model.Game;
import ru.vsu.cs.semenchenok.uno.core.model.Hand;
import ru.vsu.cs.semenchenok.uno.core.model.Player;

import java.util.List;
import java.util.Objects;

/**
 * Проверяет ходы по заданному правилу. Само правило подставляется снаружи,
 * поэтому валидатор не нужно менять, когда правила усложняются.
 */
public final class MoveValidator {

    private final PlayRule rule;

    /**
     * @param rule правило допустимости, например {@link PlayRules#STANDARD}
     */
    public MoveValidator(PlayRule rule) {
        this.rule = Objects.requireNonNull(rule, "rule");
    }

    /**
     * @param game состояние партии
     * @param card карта
     * @return {@code true}, если карту можно сыграть по правилу (наличие в руке и очередь не проверяются)
     */
    public boolean canPlay(Game game, Card card) {
        return rule.allows(game, card);
    }

    /**
     * @param game состояние партии
     * @param hand рука
     * @return карты руки, которые можно сыграть, в порядке руки
     */
    public List<Card> playableCards(Game game, Hand hand) {
        return hand.cards().stream().filter(card -> rule.allows(game, card)).toList();
    }


    /**
     * Проверяет, что игрок вообще может ходить: партия начата, не завершена, сейчас его очередь.
     *
     * @param game   состояние партии
     * @param player игрок
     * @throws IllegalMoveException если любое из условий нарушено
     */
    private void requireBasicTurn(Game game, Player player) {
        if (!game.isStarted()) {
            throw new IllegalMoveException("Партия не начата");
        }
        if (game.isFinished()) {
            throw new IllegalMoveException("Партия уже завершена");
        }
        if (game.currentPlayer() != player) {
            throw new IllegalMoveException("Сейчас не ход игрока " + player.name());
        }
    }

    /**
     * Проверяет, что игрок может ходить: партия идёт, его очередь и нет оспаривания, ждущего решения.
     *
     * @param game   состояние партии
     * @param player игрок
     * @throws IllegalMoveException если любое из условий нарушено
     */
    public void requireTurn(Game game, Player player) {
        requireBasicTurn(game, player);
        if (game.pendingChallenge() != null) {
            throw new IllegalMoveException("Сначала нужно принять «+4» или оспорить её");
        }
    }

    /**
     * Проверяет, что игрок должен решить, оспаривать ли «+4».
     *
     * @param game   состояние партии
     * @param player игрок
     * @throws IllegalMoveException если партия не идёт, не очередь игрока или оспаривать нечего
     */
    public void requireChallengeTurn(Game game, Player player) {
        requireBasicTurn(game, player);
        if (game.pendingChallenge() == null) {
            throw new IllegalMoveException("Оспаривать нечего");
        }
    }
    /**
     * Проверяет ход целиком: очередь игрока, карта в руке, карта подходит по правилу.
     *
     * @param game   состояние партии
     * @param player игрок, который ходит
     * @param card   карта, которую он играет
     * @throws IllegalMoveException если любое из условий нарушено
     */
    public void requirePlayable(Game game, Player player, Card card) {
        requireTurn(game, player);
        if (!player.hand().contains(card)) {
            throw new IllegalMoveException("У игрока " + player.name() + " нет карты " + card);
        }
        if (!rule.allows(game, card)) {
            throw new IllegalMoveException("Карту " + card + " нельзя сыграть на " + game.topCard()
                    + " (активный цвет " + game.activeColor() + ")");
        }
    }
}