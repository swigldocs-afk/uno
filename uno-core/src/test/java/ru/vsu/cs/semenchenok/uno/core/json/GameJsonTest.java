package ru.vsu.cs.semenchenok.uno.core.json;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.vsu.cs.semenchenok.uno.core.TestGames;
import ru.vsu.cs.semenchenok.uno.core.command.PlayCardCommand;
import ru.vsu.cs.semenchenok.uno.core.control.GameRunner;
import ru.vsu.cs.semenchenok.uno.core.control.PlayerController;
import ru.vsu.cs.semenchenok.uno.core.control.SimpleBot;
import ru.vsu.cs.semenchenok.uno.core.event.GameEvent;
import ru.vsu.cs.semenchenok.uno.core.extra.SwapHandsCard;
import ru.vsu.cs.semenchenok.uno.core.journal.GameJournal;
import ru.vsu.cs.semenchenok.uno.core.journal.Replay;
import ru.vsu.cs.semenchenok.uno.core.model.*;
import ru.vsu.cs.semenchenok.uno.core.random.SeededRandom;

import java.nio.file.Path;
import java.util.*;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static ru.vsu.cs.semenchenok.uno.core.TestGames.card;

class GameJsonTest {

    private final GameJson json = new GameJson(KindRegistry.standard().register(SwapHandsCard.KIND));

    private static GameJournal playJournal(int playerCount, long seed) {
        List<Card> deck = new ArrayList<>(StandartDeck.fullDeck());
        deck.addAll(SwapHandsCard.cards(1));
        List<Player> players = IntStream.rangeClosed(1, playerCount)
                .mapToObj(i -> new Player("P" + i)).toList();
        Map<Player, PlayerController> controllers = new LinkedHashMap<>();
        players.forEach(player -> controllers.put(player, new SimpleBot()));
        Game game = new Game(players, deck, new SeededRandom(seed));
        GameRunner runner = new GameRunner(game, controllers, event -> { });
        runner.run();
        return new GameJournal(seed, players.stream().map(Player::name).toList(), deck, runner.moves());
    }

    private static List<GameEvent> finish(Game game) {
        Map<Player, PlayerController> controllers = new LinkedHashMap<>();
        game.players().forEach(player -> controllers.put(player, new SimpleBot()));
        return new GameRunner(game, controllers, event -> { }).run();
    }

    private static List<Object> state(Game game) {
        Challenge c = game.pendingChallenge();
        return Arrays.asList(
                game.players().stream().map(player -> player.hand().cards()).toList(),
                game.deck().cards(),
                game.discardPile().cards(),
                game.direction(),
                game.activeColor(),
                game.players().indexOf(game.currentPlayer()),
                game.pendingPenalty(),
                game.isStarted(),
                game.isFinished(),
                game.winner() == null ? null : game.winner().name(),
                c == null ? null : List.of(c.player().name(), c.previousColor(), c.hand(), c.penalty()));
    }

    @Test
    void restoredMidGameContinuesExactlyLikeTheOriginal() {
        for (long seed = 0; seed < 40; seed++) {
            GameJournal journal = playJournal(2 + (int) (seed % 5), seed);
            int half = journal.moves().size() / 2;
            Game original = Replay.replay(journal, half).game();
            Game restored = json.gameFromJson(json.gameToJson(original));
            assertEquals(state(original), state(restored), "seed " + seed);
            assertEquals(finish(original), finish(restored), "seed " + seed);
            assertEquals(state(original), state(restored), "seed " + seed);
        }
    }

    @Test
    void journalSurvivesRoundTrip() {
        for (long seed = 0; seed < 20; seed++) {
            GameJournal journal = playJournal(3, seed);
            assertEquals(journal, json.journalFromJson(json.journalToJson(journal)), "seed " + seed);
        }
    }

    @Test
    void journalFromJsonReplaysToTheSamePosition() {
        GameJournal journal = playJournal(4, 99);
        Game original = Replay.replay(journal).game();
        Game fromJson = Replay.replay(json.journalFromJson(json.journalToJson(journal))).game();
        assertEquals(state(original), state(fromJson));
    }

    @Test
    void gameAndJournalCanBeSavedToFilesAndLoaded(@TempDir Path dir) {
        GameJournal journal = playJournal(3, 8);
        Game game = Replay.replay(journal, journal.moves().size() / 2).game();
        json.saveGame(game, dir.resolve("game.json"));
        json.saveJournal(journal, dir.resolve("journal.json"));
        assertEquals(state(game), state(json.loadGame(dir.resolve("game.json"))));
        assertEquals(journal, json.loadJournal(dir.resolve("journal.json")));
    }

    @Test
    void pendingPenaltyIsPreserved() {
        Game game = TestGames.started(3);
        Card plusTwo = new Card(Color.RED, ActionKinds.DRAW_TWO);
        TestGames.setTop(game, card(Color.RED, 3), Color.RED);
        TestGames.setHand(game.players().get(0), plusTwo, card(Color.GREEN, 1), card(Color.BLUE, 2));
        new PlayCardCommand(game.currentPlayer(), plusTwo, null, false).execute(game);
        Game restored = json.gameFromJson(json.gameToJson(game));
        assertEquals(2, restored.pendingPenalty());
        assertEquals(state(game), state(restored));
    }

    @Test
    void pendingChallengeIsPreservedWithItsHandSnapshot() {
        Game game = TestGames.started(3);
        Card wildFour = new Card(Color.WILD, ActionKinds.WILD_DRAW_FOUR);
        TestGames.setTop(game, card(Color.RED, 3), Color.RED);
        TestGames.setHand(game.players().get(0), wildFour, card(Color.RED, 5), card(Color.GREEN, 1));
        new PlayCardCommand(game.currentPlayer(), wildFour, Color.BLUE, false).execute(game);
        Game restored = json.gameFromJson(json.gameToJson(game));
        Challenge challenge = restored.pendingChallenge();
        assertNotNull(challenge);
        assertEquals("P1", challenge.player().name());
        assertSame(restored.players().get(0), challenge.player());
        assertEquals(Color.RED, challenge.previousColor());
        assertEquals(List.of(card(Color.RED, 5), card(Color.GREEN, 1)), challenge.hand());
        assertEquals(4, challenge.penalty());
        assertEquals(Color.BLUE, restored.activeColor());
    }

    @Test
    void notStartedGameSurvivesRoundTrip() {
        Game game = TestGames.newGame(3, 4);
        Game restored = json.gameFromJson(json.gameToJson(game));
        assertFalse(restored.isStarted());
        assertNull(restored.activeColor());
        assertEquals(108, restored.deck().size());
        restored.start();
        game.start();
        assertEquals(state(game), state(restored));
    }

    @Test
    void unknownKindIdIsRejected() {
        String text = json.journalToJson(playJournal(2, 1));
        GameJson withoutSwap = new GameJson(KindRegistry.standard());
        assertThrows(IllegalArgumentException.class, () -> withoutSwap.journalFromJson(text));
    }

    @Test
    void malformedJsonIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> json.gameFromJson("{ это не json"));
        assertThrows(IllegalArgumentException.class, () -> json.journalFromJson(""));
    }

    @Test
    void gameWithPlainRandomCannotBeSaved() {
        List<Player> players = List.of(new Player("A"), new Player("B"));
        Game game = new Game(players, StandartDeck.fullDeck(), new Random(1));
        assertThrows(IllegalStateException.class, () -> json.gameToJson(game));
    }

    @Test
    void registryRejectsDifferentKindWithSameId() {
        KindRegistry registry = KindRegistry.standard();
        CardKind impostor = new CardKind("skip", 99, false, context -> { });
        assertThrows(IllegalArgumentException.class, () -> registry.register(impostor));
        assertDoesNotThrow(() -> registry.register(ActionKinds.SKIP));
    }
}