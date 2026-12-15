package ru.vsu.cs.semenchenok.uno.core.event;

/**
 * Игрок не стал оспаривать и берёт штраф.
 *
 * @param player имя игрока
 */
public record ChallengeDeclined(String player) implements GameEvent {
}