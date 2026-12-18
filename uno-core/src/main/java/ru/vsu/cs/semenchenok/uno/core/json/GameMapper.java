package ru.vsu.cs.semenchenok.uno.core.json;

import ru.vsu.cs.semenchenok.uno.core.journal.GameJournal;
import ru.vsu.cs.semenchenok.uno.core.journal.Move;
import ru.vsu.cs.semenchenok.uno.core.journal.MoveType;
import ru.vsu.cs.semenchenok.uno.core.json.JsonDtos.*;
import ru.vsu.cs.semenchenok.uno.core.model.*;
import ru.vsu.cs.semenchenok.uno.core.random.SeededRandom;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Перевод модели в DTO и обратно. Виды карт восстанавливаются через {@link KindRegistry}.
 */
final class GameMapper {

    private GameMapper() {
    }

    static CardDto toDto(Card card) {
        return new CardDto(card.color().name(), card.kind().id());
    }

    static List<CardDto> toDtos(Collection<Card> cards) {
        return cards.stream().map(GameMapper::toDto).toList();
    }

    static Card fromDto(CardDto dto, KindRegistry registry) {
        return new Card(Color.valueOf(dto.color()), registry.get(dto.kind()));
    }

    static List<Card> fromDtos(List<CardDto> dtos, KindRegistry registry) {
        return dtos.stream().map(dto -> fromDto(dto, registry)).toList();
    }

    // ---------- журнал ----------

    static JournalDto toDto(GameJournal journal) {
        List<MoveDto> moves = journal.moves().stream()
                .map(move -> new MoveDto(move.player(), move.type().name(),
                        move.card() == null ? null : toDto(move.card()),
                        move.chosenColor() == null ? null : move.chosenColor().name(),
                        move.declaresLastCard()))
                .toList();
        return new JournalDto(journal.seed(), journal.playerNames(), toDtos(journal.deck()), moves);
    }

    static GameJournal fromDto(JournalDto dto, KindRegistry registry) {
        List<Move> moves = dto.moves().stream()
                .map(move -> new Move(move.player(), MoveType.valueOf(move.type()),
                        move.card() == null ? null : fromDto(move.card(), registry),
                        move.chosenColor() == null ? null : Color.valueOf(move.chosenColor()),
                        move.declaresLastCard()))
                .toList();
        return new GameJournal(dto.seed(), dto.players(), fromDtos(dto.deck(), registry), moves);
    }

    // ---------- состояние партии ----------

    static GameDto toDto(Game game) {
        if (!(game.random() instanceof SeededRandom random)) {
            throw new IllegalStateException(
                    "Сохранить можно только партию с генератором SeededRandom, иначе не восстановить случайности");
        }
        List<PlayerDto> players = game.players().stream()
                .map(player -> new PlayerDto(player.name(), toDtos(player.hand().cards())))
                .toList();
        Challenge challenge = game.pendingChallenge();
        ChallengeDto challengeDto = challenge == null ? null : new ChallengeDto(
                challenge.player().name(), challenge.previousColor().name(),
                toDtos(challenge.hand()), challenge.penalty());
        return new GameDto(players, toDtos(game.deck().cards()), toDtos(game.discardPile().cards()),
                game.direction().name(), game.players().indexOf(game.currentPlayer()),
                game.activeColor() == null ? null : game.activeColor().name(),
                game.isStarted(), game.isFinished(),
                game.winner() == null ? null : game.winner().name(),
                game.pendingPenalty(), challengeDto, random.seed(), random.calls());
    }

    static Game fromDto(GameDto dto, KindRegistry registry) {
        Map<String, Player> byName = new HashMap<>();
        List<Player> players = dto.players().stream().map(playerDto -> {
            Player player = new Player(playerDto.name());
            fromDtos(playerDto.hand(), registry).forEach(card -> player.hand().add(card));
            byName.put(player.name(), player);
            return player;
        }).toList();

        Challenge challenge = null;
        if (dto.challenge() != null) {
            ChallengeDto c = dto.challenge();
            challenge = new Challenge(find(byName, c.player()), Color.valueOf(c.previousColor()),
                    fromDtos(c.hand(), registry), c.penalty());
        }
        Player winner = dto.winner() == null ? null : find(byName, dto.winner());
        Color activeColor = dto.activeColor() == null ? null : Color.valueOf(dto.activeColor());
        return Game.restore(players, fromDtos(dto.deck(), registry), fromDtos(dto.discard(), registry),
                SeededRandom.restore(dto.seed(), dto.randomCalls()),
                Direction.valueOf(dto.direction()), dto.currentIndex(), activeColor,
                dto.started(), dto.finished(), winner, dto.pendingPenalty(), challenge);
    }

    private static Player find(Map<String, Player> byName, String name) {
        Player player = byName.get(name);
        if (player == null) {
            throw new IllegalArgumentException("В снимке неизвестный игрок: " + name);
        }
        return player;
    }
}