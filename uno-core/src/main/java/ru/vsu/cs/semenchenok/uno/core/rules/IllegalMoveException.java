package ru.vsu.cs.semenchenok.uno.core.rules;

/**
 * Недопустимый ход: не твоя очередь, карты нет в руке, карта не подходит по правилам
 * или партия не начата. Наследует {@link IllegalStateException}, как обещает {@code Command}.
 */
public class IllegalMoveException extends IllegalStateException {

    public IllegalMoveException(String message) {
        super(message);
    }
}