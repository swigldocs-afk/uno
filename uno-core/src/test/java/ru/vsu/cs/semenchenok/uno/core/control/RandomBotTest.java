package ru.vsu.cs.semenchenok.uno.core.control;

import org.junit.jupiter.api.Test;
import ru.vsu.cs.semenchenok.uno.core.TestGames;
import ru.vsu.cs.semenchenok.uno.core.command.DrawCardCommand;
import ru.vsu.cs.semenchenok.uno.core.command.PlayCardCommand;
import ru.vsu.cs.semenchenok.uno.core.event.GameEvent;
import ru.vsu.cs.semenchenok.uno.core.journal.GameJournal;
import ru.vsu.cs.semenchenok.uno.core.journal.Move;
import ru.vsu.cs.semenchenok.uno.core.journal.MoveType;
import ru.vsu.cs.semenchenok.uno.core.journal.Replay;
import ru.vsu.cs.semenchenok.uno.core.model.*;
import ru.vsu.cs.semenchenok.uno.core.random.SeededRandom;

import java.util.*;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static ru.vsu.cs.semenchenok.uno.core.TestGames.card;

class RandomBotTest {

    private static Game gameWithHand(Card... hand) {
        Game game = TestGames.started(3);
        TestGames.setTop(game, card(Color.RED, 3), Color.RED);
        TestGames.setHand(game.players().get(0), hand);
        return game;
    }

    @Test
    void drawsWhenNothingIsPlayable() {
        Game game = gameWithHand(card(Color.GREEN, 8), card(Color.BLUE, 2));
        RandomBot bot = new RandomBot(new Random(1));
        assertInstanceOf(DrawCardCommand.class, bot.chooseMove(game, game.currentPlayer()));
    }

    @Test
    void playsOnlyPlayableCards() {
        Game game = gameWithHand(card(Color.RED, 9), card(Color.GREEN, 8), card(Color.RED, 1), card(Color.BLUE, 3));
        for (long seed = 0; seed < 50; seed++) {
            Move move = new RandomBot(new Random(seed)).chooseMove(game, game.currentPlayer()).toMove();
            assertEquals(MoveType.PLAY, move.type());
            assertTrue(List.of(card(Color.RED, 9), card(Color.RED, 1), card(Color.BLUE, 3)).contains(move.card()),
                    "seed " + seed);
        }
    }

    @Test
    void sameBotSeedGivesSameChoice() {
        Game game = gameWithHand(card(Color.RED, 9), card(Color.RED, 1), card(Color.RED, 5), card(Color.RED, 7));
        Move first = new RandomBot(new Random(5)).chooseMove(game, game.currentPlayer()).toMove();
        Move second = new RandomBot(new Random(5)).chooseMove(game, game.currentPlayer()).toMove();
        assertEquals(first, second);
    }

    @Test
    void wildColorIsAlwaysARegularColor() {
        Game game = gameWithHand(new Card(Color.WILD, ActionKinds.WILD), card(Color.GREEN, 1));
        Set<Color> seen = new HashSet<>();
        for (long seed = 0; seed < 100; seed++) {
            Move move = new RandomBot(new Random(seed)).chooseMove(game, game.currentPlayer()).toMove();
            assertNotNull(move.chosenColor());
            assertFalse(move.chosenColor().isWild());
            seen.add(move.chosenColor());
        }
        assertEquals(4, seen.size());
    }

    @Test
    void sometimesChallengesAndSometimesDeclines() {
        Game game = TestGames.started(3);
        Card wildFour = new Card(Color.WILD, ActionKinds.WILD_DRAW_FOUR);
        TestGames.setTop(game, card(Color.RED, 3), Color.RED);
        TestGames.setHand(game.players().get(0), wildFour, card(Color.GREEN, 1), card(Color.BLUE, 2));
        new PlayCardCommand(game.currentPlayer(), wildFour, Color.BLUE, false).execute(game);
        Set<MoveType> types = new HashSet<>();
        for (long seed = 0; seed < 200; seed++) {
            types.add(new RandomBot(new Random(seed)).chooseMove(game, game.currentPlayer()).toMove().type());
        }
        assertEquals(Set.of(MoveType.CHALLENGE, MoveType.DECLINE), types);
    }

    @Test
    void gamesWithRandomBotsFinishAndKeepAllCards() {
        for (long seed = 0; seed < 100; seed++) {
            List<Player> players = IntStream.rangeClosed(1, 2 + (int) (seed % 4))
                    .mapToObj(i -> new Player("P" + i)).toList();
            Map<Player, PlayerController> controllers = new LinkedHashMap<>();
            long botSeed = seed * 31;
            players.forEach(player -> controllers.put(player, new RandomBot(new Random(botSeed + controllers.size()))));
            Game game = new Game(players, StandartDeck.fullDeck(), new SeededRandom(seed));
            new GameRunner(game, controllers, event -> { }).run();
            int total = game.deck().size() + game.discardPile().size()
                    + players.stream().mapToInt(p -> p.hand().size()).sum();
            assertTrue(game.isFinished(), "seed " + seed);
            assertEquals(108, total, "seed " + seed);
        }
    }

    @Test
    void replayStillMatchesWhenBotsUseRandomness() {
        for (long seed = 0; seed < 30; seed++) {
            List<Card> deck = StandartDeck.fullDeck();
            List<Player> players = IntStream.rangeClosed(1, 3).mapToObj(i -> new Player("P" + i)).toList();
            Map<Player, PlayerController> controllers = new LinkedHashMap<>();
            long botSeed = seed * 31;
            players.forEach(player -> controllers.put(player, new RandomBot(new Random(botSeed + controllers.size()))));
            Game game = new Game(players, deck, new SeededRandom(seed));
            GameRunner runner = new GameRunner(game, controllers, event -> { });
            List<GameEvent> events = runner.run();
            GameJournal journal = new GameJournal(seed, players.stream().map(Player::name).toList(),
                    deck, runner.moves());
            assertEquals(events, Replay.replay(journal).events(), "seed " + seed);
        }
    }
}
