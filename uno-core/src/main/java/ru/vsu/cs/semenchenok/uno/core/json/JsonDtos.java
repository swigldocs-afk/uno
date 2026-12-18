package ru.vsu.cs.semenchenok.uno.core.json;

import java.util.List;

/**
 * Данные в том виде, в каком они лежат в JSON: только строки, числа и списки.
 */
public final class JsonDtos {

    private JsonDtos() {
    }

    public record CardDto(String color, String kind) {
    }

    public record MoveDto(String player, String type, CardDto card, String chosenColor,
                          boolean declaresLastCard) {
    }

    public record JournalDto(long seed, List<String> players, List<CardDto> deck, List<MoveDto> moves) {
    }

    public record PlayerDto(String name, List<CardDto> hand) {
    }

    public record ChallengeDto(String player, String previousColor, List<CardDto> hand, int penalty) {
    }

    public record GameDto(List<PlayerDto> players, List<CardDto> deck, List<CardDto> discard,
                          String direction, int currentIndex, String activeColor,
                          boolean started, boolean finished, String winner,
                          int pendingPenalty, ChallengeDto challenge,
                          long seed, long randomCalls) {
    }
}