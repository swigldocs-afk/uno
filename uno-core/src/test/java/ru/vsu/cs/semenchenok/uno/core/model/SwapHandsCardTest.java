package ru.vsu.cs.semenchenok.uno.core.model;

import org.junit.jupiter.api.Test;
import ru.vsu.cs.semenchenok.uno.core.TestGames;
import ru.vsu.cs.semenchenok.uno.core.command.PlayCardCommand;
import ru.vsu.cs.semenchenok.uno.core.control.GameRunner;
import ru.vsu.cs.semenchenok.uno.core.control.PlayerController;
import ru.vsu.cs.semenchenok.uno.core.control.SimpleBot;
import ru.vsu.cs.semenchenok.uno.core.event.GameEvent;
import ru.vsu.cs.semenchenok.uno.core.event.HandsSwapped;
import ru.vsu.cs.semenchenok.uno.core.extra.SwapHandsCard;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static ru.vsu.cs.semenchenok.uno.core.TestGames.card;

class SwapHandsCardTest {

    private static final Card RED_SWAP = new Card(Color.RED, SwapHandsCard.KIND);

    /** P1: обмен и три карты, P2: две карты. На сбросе красная тройка. */
    private static Game newGame() {
        Game game = TestGames.started(3);
        TestGames.setTop(game, card(Color.RED, 3), Color.RED);
        TestGames.setHand(game.players().get(0),
                RED_SWAP, card(Color.GREEN, 1), card(Color.BLUE, 2), card(Color.YELLOW, 4));
        TestGames.setHand(game.players().get(1), card(Color.BLUE, 5), card(Color.GREEN, 6));
        return game;
    }

    private static List<GameEvent> play(Game game) {
        return new PlayCardCommand(game.currentPlayer(), RED_SWAP, null, false).execute(game);
    }

    @Test
    void swapExchangesHandsWithNextPlayer() {
        Game game = newGame();
        play(game);
        assertEquals(List.of(card(Color.BLUE, 5), card(Color.GREEN, 6)), game.players().get(0).hand().cards());
        assertEquals(List.of(card(Color.GREEN, 1), card(Color.BLUE, 2), card(Color.YELLOW, 4)),
                game.players().get(1).hand().cards());
        assertEquals("P2", game.currentPlayer().name());
    }

    @Test
    void swapFollowsDirection() {
        Game game = newGame();
        game.reverseDirection();
        TestGames.setHand(game.players().get(2), card(Color.BLUE, 9), card(Color.GREEN, 9));
        play(game);
        assertEquals(List.of(card(Color.BLUE, 9), card(Color.GREEN, 9)), game.players().get(0).hand().cards());
        assertEquals(2, game.players().get(1).hand().size());
    }

    @Test
    void swapEmitsEvent() {
        List<GameEvent> events = play(newGame());
        assertTrue(events.contains(new HandsSwapped("P1", "P2")));
    }

    @Test
    void playingSwapAsLastCardWinsWithoutSwapping() {
        Game game = newGame();
        TestGames.setHand(game.players().get(0), RED_SWAP);
        List<GameEvent> events = play(game);
        assertTrue(game.isFinished());
        assertSame(game.players().get(0), game.winner());
        assertEquals(2, game.players().get(1).hand().size());
        assertTrue(events.stream().noneMatch(event -> event instanceof HandsSwapped));
    }

    @Test
    void cardsFactoryBuildsRequestedCopiesPerColor() {
        assertEquals(8, SwapHandsCard.cards(2).size());
        assertEquals(40, SwapHandsCard.cards(1).get(0).points());
    }

    @Test
    void gamesWithExtraCardsFinishAndKeepAllCards() {
        for (long seed = 0; seed < 100; seed++) {
            List<Card> deck = new ArrayList<>(StandartDeck.fullDeck());
            deck.addAll(SwapHandsCard.cards(2));
            List<Player> players = IntStream.rangeClosed(1, 2 + (int) (seed % 4))
                    .mapToObj(i -> new Player("P" + i)).toList();
            Map<Player, PlayerController> controllers = new LinkedHashMap<>();
            players.forEach(player -> controllers.put(player, new SimpleBot()));
            Game game = new Game(players, deck, new Random(seed));
            new GameRunner(game, controllers, event -> { }).run();
            int total = game.deck().size() + game.discardPile().size()
                    + players.stream().mapToInt(p -> p.hand().size()).sum();
            assertTrue(game.isFinished(), "seed " + seed);
            assertEquals(116, total, "seed " + seed);
        }
    }
}