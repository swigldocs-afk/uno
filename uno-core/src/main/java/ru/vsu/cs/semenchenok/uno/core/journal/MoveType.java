package ru.vsu.cs.semenchenok.uno.core.journal;

/**
 * Вид хода в журнале.
 */
public enum MoveType {
    /** Сыграть карту. */
    PLAY,
    /** Взять карту (или накопленный штраф). */
    DRAW,
    /** Оспорить «+4». */
    CHALLENGE,
    /** Не оспаривать «+4». */
    DECLINE
}