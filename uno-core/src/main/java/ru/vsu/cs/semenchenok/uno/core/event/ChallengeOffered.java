package ru.vsu.cs.semenchenok.uno.core.event;

/**
 * Сыграна «+4»: следующий игрок может принять штраф или оспорить карту.
 *
 * @param target     имя игрока, который принимает решение
 * @param challenged имя игрока, сыгравшего карту
 * @param penalty    сколько карт грозит взять
 */
public record ChallengeOffered(String target, String challenged, int penalty) implements GameEvent {
}