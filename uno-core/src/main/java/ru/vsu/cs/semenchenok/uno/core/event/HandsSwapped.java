package ru.vsu.cs.semenchenok.uno.core.event;

/**
 * Два игрока обменялись руками.
 *
 * @param player имя игрока, сыгравшего карту
 * @param other  имя игрока, с которым он обменялся
 */
public record HandsSwapped(String player, String other) implements GameEvent {
}