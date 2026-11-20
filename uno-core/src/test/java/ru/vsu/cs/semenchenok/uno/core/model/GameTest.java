package ru.vsu.cs.semenchenok.uno.core.model;

import org.junit.jupiter.api.Test;
import ru.vsu.cs.semenchenok.uno.core.effect.CardEffect;
import ru.vsu.cs.semenchenok.uno.core.event.GameEvent;
import ru.vsu.cs.semenchenok.uno.core.event.GameStarted;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {

    private static final CardEffect SOME_EFFECT = context -> { };
    private static final CardKind ACTION = new CardKind("test-action", 20, false, SOME_EFFECT);
    private static final CardKind WILD = new CardKind("test-wild", 50, true, SOME_EFFECT);

    private static List<Player> players(int count) {
        return IntStream.rangeClosed(1, count).mapToObj(i -> new Player("P" + i)).toList();
    }

    private static Game standardGame(int playerCount, long seed) {
        return new Game(players(playerCount), StandartDeck.numberCards(), new Random(seed));
    }

    @Test
    void rejectsSinglePlayer() {
        assertThrows(IllegalArgumentException.class, () -> standardGame(1, 1));
    }

    @Test
    void rejectsTooManyPlayers() {
        assertThrows(IllegalArgumentException.class, () -> standardGame(11, 1));
    }

    @Test
    void rejectsDuplicateNames() {
        List<Player> twins = List.of(new Player("A"), new Player("A"));
        assertThrows(IllegalArgumentException.class,
                () -> new Game(twins, StandartDeck.numberCards(), new Random(1)));
    }

    @Test
    void rejectsDeckTooSmallForDealing() {
        List<Card> tooFew = StandartDeck.numberCards().subList(0, 14);
        assertThrows(IllegalArgumentException.class, () -> new Game(players(2), tooFew, new Random(1)));
    }

    @Test
    void startDealsSevenCardsToEachPlayer() {
        Game game = standardGame(3, 1);
        game.start();
        for (Player player : game.players()) {
            assertEquals(Game.HAND_SIZE, player.hand().size());
        }
        assertEquals(76 - 3 * Game.HAND_SIZE - 1, game.deck().size());
    }

    @Test
    void startOpensOneCardAndSetsActiveColor() {
        Game game = standardGame(2, 1);
        game.start();
        assertEquals(1, game.discardPile().size());
        assertEquals(game.topCard().color(), game.activeColor());
        assertTrue(game.isStarted());
    }

    @Test
    void sameSeedGivesSameDeal() {
        Game first = standardGame(4, 5);
        Game second = standardGame(4, 5);
        first.start();
        second.start();
        for (int i = 0; i < 4; i++) {
            assertEquals(first.players().get(i).hand().cards(), second.players().get(i).hand().cards());
        }
        assertEquals(first.topCard(), second.topCard());
        assertEquals(first.deck().cards(), second.deck().cards());
    }

    @Test
    void startTwiceThrows() {
        Game game = standardGame(2, 1);
        game.start();
        assertThrows(IllegalStateException.class, game::start);
    }

    @Test
    void startingCardIsNeverActionOrWild() {
        for (long seed = 0; seed < 50; seed++) {
            List<Card> cards = new ArrayList<>(StandartDeck.numberCards().subList(0, 15));
            for (int i = 0; i < 5; i++) {
                cards.add(new Card(Color.WILD, WILD));
                cards.add(new Card(Color.RED, ACTION));
            }
            Game game = new Game(players(2), cards, new Random(seed));
            game.start();
            assertFalse(game.topCard().isWild(), "seed " + seed);
            assertNotEquals(ACTION, game.topCard().kind(), "seed " + seed);
        }
    }

    @Test
    void startFailsWhenThereIsNoNumberCardForStart() {
        List<Card> cards = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            cards.add(new Card(Color.WILD, WILD));
        }
        Game game = new Game(players(2), cards, new Random(1));
        assertThrows(IllegalStateException.class, game::start);
    }

    @Test
    void advanceMovesClockwiseAndWraps() {
        Game game = standardGame(3, 1);
        assertEquals("P1", game.currentPlayer().name());
        assertEquals("P2", game.advance().name());
        assertEquals("P3", game.advance().name());
        assertEquals("P1", game.advance().name());
    }

    @Test
    void reverseThenAdvanceGoesBackAndWraps() {
        Game game = standardGame(3, 1);
        game.reverseDirection();
        assertEquals(Direction.COUNTER_CLOCKWISE, game.direction());
        assertEquals("P3", game.advance().name());
        assertEquals("P2", game.advance().name());
    }

    @Test
    void nextPlayerDoesNotMoveTurn() {
        Game game = standardGame(3, 1);
        assertEquals("P2", game.nextPlayer().name());
        assertEquals("P1", game.currentPlayer().name());
    }

    @Test
    void startEventDescribesGame() {
        Game game = standardGame(2, 1);
        List<GameEvent> events = game.start();
        assertEquals(1, events.size());
        GameStarted event = (GameStarted) events.get(0);
        assertEquals(List.of("P1", "P2"), event.playerNames());
        assertEquals(game.topCard(), event.firstCard());
        assertEquals("P1", event.firstPlayer());
    }

    @Test
    void setActiveColorRejectsWild() {
        Game game = standardGame(2, 1);
        assertThrows(IllegalArgumentException.class, () -> game.setActiveColor(Color.WILD));
        game.setActiveColor(Color.GREEN);
        assertEquals(Color.GREEN, game.activeColor());
    }
}