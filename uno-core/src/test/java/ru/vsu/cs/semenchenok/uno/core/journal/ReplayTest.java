package ru.vsu.cs.semenchenok.uno.core.journal;

import org.junit.jupiter.api.Test;
import ru.vsu.cs.semenchenok.uno.core.TestGames;
import ru.vsu.cs.semenchenok.uno.core.command.ChallengeCommand;
import ru.vsu.cs.semenchenok.uno.core.command.DrawCardCommand;
import ru.vsu.cs.semenchenok.uno.core.command.PlayCardCommand;
import ru.vsu.cs.semenchenok.uno.core.control.GameRunner;
import ru.vsu.cs.semenchenok.uno.core.control.PlayerController;
import ru.vsu.cs.semenchenok.uno.core.control.SimpleBot;
import ru.vsu.cs.semenchenok.uno.core.event.GameEvent;
import ru.vsu.cs.semenchenok.uno.core.extra.SwapHandsCard;
import ru.vsu.cs.semenchenok.uno.core.model.*;
import ru.vsu.cs.semenchenok.uno.core.rules.IllegalMoveException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static ru.vsu.cs.semenchenok.uno.core.TestGames.card;

class ReplayTest {

    private record Played(GameJournal journal, Game game, List<GameEvent> events) {
    }

    /** Играет партию ботов и записывает журнал. */
    private static Played play(int playerCount, long seed) {
        List<Card> deck = new ArrayList<>(StandartDeck.fullDeck());
        deck.addAll(SwapHandsCard.cards(1));
        List<Player> players = IntStream.rangeClosed(1, playerCount)
                .mapToObj(i -> new Player("P" + i)).toList();
        Map<Player, PlayerController> controllers = new LinkedHashMap<>();
        players.forEach(player -> controllers.put(player, new SimpleBot()));
        Game game = new Game(players, deck, new Random(seed));
        GameRunner runner = new GameRunner(game, controllers, event -> { });
        List<GameEvent> events = runner.run();
        GameJournal journal = new GameJournal(seed, players.stream().map(Player::name).toList(), deck, runner.moves());
        return new Played(journal, game, events);
    }

    private static List<Object> state(Game game) {
        return List.of(
                game.players().stream().map(player -> player.hand().cards()).toList(),
                game.deck().cards(),
                game.discardPile().cards(),
                game.direction(),
                game.activeColor(),
                game.currentPlayer().name(),
                game.pendingPenalty(),
                game.isFinished(),
                game.winner() == null ? "" : game.winner().name());
    }

    @Test
    void replayReproducesFinalPositionAndAllEvents() {
        for (long seed = 0; seed < 50; seed++) {
            Played original = play(2 + (int) (seed % 5), seed);
            Replay.Result replayed = Replay.replay(original.journal());
            assertEquals(state(original.game()), state(replayed.game()), "seed " + seed);
            assertEquals(original.events(), replayed.events(), "seed " + seed);
        }
    }

    @Test
    void replayOfZeroMovesIsJustAfterTheDeal() {
        Played original = play(3, 7);
        Replay.Result start = Replay.replay(original.journal(), 0);
        Game fresh = new Game(
                original.journal().playerNames().stream().map(Player::new).toList(),
                original.journal().deck(), new Random(7));
        fresh.start();
        assertEquals(state(fresh), state(start.game()));
        assertFalse(start.game().isFinished());
    }

    @Test
    void replayOfPrefixStopsMidGame() {
        Played original = play(4, 11);
        int half = original.journal().moves().size() / 2;
        Replay.Result partial = Replay.replay(original.journal(), half);
        assertFalse(partial.game().isFinished());
        assertTrue(partial.events().size() < original.events().size());
    }

    @Test
    void moveCountOutOfRangeIsRejected() {
        GameJournal journal = play(3, 3).journal();
        assertThrows(IllegalArgumentException.class, () -> Replay.replay(journal, -1));
        assertThrows(IllegalArgumentException.class,
                () -> Replay.replay(journal, journal.moves().size() + 1));
    }

    @Test
    void illegalMoveInJournalIsRejected() {
        GameJournal good = play(3, 3).journal();
        List<Move> moves = List.of(new Move("P2", MoveType.DRAW, null, null, false));
        GameJournal tampered = new GameJournal(good.seed(), good.playerNames(), good.deck(), moves);
        assertThrows(IllegalMoveException.class, () -> Replay.replay(tampered));
    }

    @Test
    void unknownPlayerInJournalIsRejected() {
        GameJournal good = play(3, 3).journal();
        List<Move> moves = List.of(new Move("Нет такого", MoveType.DRAW, null, null, false));
        GameJournal tampered = new GameJournal(good.seed(), good.playerNames(), good.deck(), moves);
        assertThrows(IllegalArgumentException.class, () -> Replay.replay(tampered));
    }

    @Test
    void journalCopiesItsLists() {
        List<Move> moves = new ArrayList<>();
        GameJournal journal = new GameJournal(1, List.of("A", "B"), List.of(), moves);
        moves.add(new Move("A", MoveType.DRAW, null, null, false));
        assertTrue(journal.moves().isEmpty());
    }

    @Test
    void playMoveRequiresCard() {
        assertThrows(IllegalArgumentException.class, () -> new Move("A", MoveType.PLAY, null, null, false));
    }

    @Test
    void commandsDescribeThemselvesForTheJournal() {
        Player player = new Player("A");
        Card card = card(Color.RED, 5);
        assertEquals(new Move("A", MoveType.PLAY, card, null, true),
                new PlayCardCommand(player, card, null, true).toMove());
        assertEquals(new Move("A", MoveType.DRAW, null, null, false), new DrawCardCommand(player).toMove());
        assertEquals(MoveType.CHALLENGE, ChallengeCommand.challenge(player).toMove().type());
        assertEquals(MoveType.DECLINE, ChallengeCommand.decline(player).toMove().type());
    }

    @Test
    void runnerRecordsOnlySuccessfulMovesInOrder() {
        Played played = play(3, 21);
        List<Move> moves = played.journal().moves();
        assertFalse(moves.isEmpty());
        assertEquals(moves.get(0).player(), "P1");
        Move last = moves.get(moves.size() - 1);
        assertEquals(MoveType.PLAY, last.type());
        assertEquals(played.game().winner().name(), last.player());
    }

    @Test
    void replayDoesNotNeedTheOriginalGameObjects() {
        Played original = play(3, 5);
        Game replayed = Replay.replay(original.journal()).game();
        assertNotSame(original.game(), replayed);
        assertNotSame(original.game().players().get(0), replayed.players().get(0));
        assertEquals(original.game().winner().name(), replayed.winner().name());
    }
}