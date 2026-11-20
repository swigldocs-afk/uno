package ru.vsu.cs.semenchenok.uno.core.rules;

import org.junit.jupiter.api.Test;
import ru.vsu.cs.semenchenok.uno.core.effect.Effects;
import ru.vsu.cs.semenchenok.uno.core.model.*;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class MoveValidatorTest {

    private static final CardKind WILD_KIND = new CardKind("test-wild", 50, true, Effects.NONE);
    private final MoveValidator validator = new MoveValidator(PlayRules.STANDARD);

    private static Card card(Color color, int digit) {
        return new Card(color, NumberKinds.of(digit));
    }

    private static Game newGame() {
        return new Game(List.of(new Player("A"), new Player("B")),
                StandartDeck.numberCards(), new Random(1));
    }

    /** Начатая партия, где на сбросе лежит красная тройка и активен красный. Ходит игрок A. */
    private static Game startedGameWithRedThree() {
        Game game = newGame();
        game.start();
        game.discardPile().put(card(Color.RED, 3));
        game.setActiveColor(Color.RED);
        return game;
    }

    @Test
    void playableCardsKeepOnlyFittingCardsInHandOrder() {
        Game game = startedGameWithRedThree();
        Hand hand = new Hand();
        hand.add(card(Color.RED, 1));
        hand.add(card(Color.GREEN, 8));
        hand.add(card(Color.BLUE, 3));
        assertEquals(List.of(card(Color.RED, 1), card(Color.BLUE, 3)),
                validator.playableCards(game, hand));
    }

    @Test
    void playableCardsAreEmptyWhenNothingFits() {
        Game game = startedGameWithRedThree();
        Hand hand = new Hand();
        hand.add(card(Color.GREEN, 8));
        assertTrue(validator.playableCards(game, hand).isEmpty());
    }

    @Test
    void canPlayFollowsTheRule() {
        Game game = startedGameWithRedThree();
        assertTrue(validator.canPlay(game, card(Color.RED, 9)));
        assertFalse(validator.canPlay(game, card(Color.GREEN, 9)));
    }

    @Test
    void validMovePasses() {
        Game game = startedGameWithRedThree();
        Player current = game.currentPlayer();
        current.hand().add(card(Color.RED, 9));
        assertDoesNotThrow(() -> validator.requirePlayable(game, current, card(Color.RED, 9)));
    }

    @Test
    void moveBeforeStartIsRejected() {
        Game game = newGame();
        Player player = game.players().get(0);
        assertThrows(IllegalMoveException.class,
                () -> validator.requirePlayable(game, player, card(Color.RED, 1)));
    }

    @Test
    void moveOutOfTurnIsRejected() {
        Game game = startedGameWithRedThree();
        Player other = game.players().get(1);
        other.hand().add(card(Color.RED, 9));
        assertThrows(IllegalMoveException.class,
                () -> validator.requirePlayable(game, other, card(Color.RED, 9)));
    }

    @Test
    void cardNotInHandIsRejectedEvenIfItFitsTheRule() {
        Game game = startedGameWithRedThree();
        Player current = game.currentPlayer();
        assertThrows(IllegalMoveException.class,
                () -> validator.requirePlayable(game, current, new Card(Color.WILD, WILD_KIND)));
    }

    @Test
    void cardThatDoesNotFitIsRejected() {
        Game game = startedGameWithRedThree();
        Player current = game.currentPlayer();
        current.hand().add(card(Color.GREEN, 8));
        assertThrows(IllegalMoveException.class,
                () -> validator.requirePlayable(game, current, card(Color.GREEN, 8)));
    }

    @Test
    void illegalMoveIsIllegalState() {
        assertInstanceOf(IllegalStateException.class, new IllegalMoveException("x"));
    }
}