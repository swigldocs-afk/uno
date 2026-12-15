package ru.vsu.cs.semenchenok.uno.core.event;

import ru.vsu.cs.semenchenok.uno.core.model.Card;

import java.util.List;

/**
 * Оспаривание состоялось, рука проверена.
 *
 * @param challenger   имя оспорившего
 * @param challenged   имя игрока, сыгравшего «+4»
 * @param revealedHand рука проверяемого в момент розыгрыша
 * @param successful   {@code true}, если у него была карта прежнего цвета (оспаривание верное)
 */
public record ChallengeResolved(String challenger, String challenged, List<Card> revealedHand, boolean successful) implements GameEvent {
}