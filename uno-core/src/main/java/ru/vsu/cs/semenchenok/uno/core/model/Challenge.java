package ru.vsu.cs.semenchenok.uno.core.model;

import java.util.List;
import java.util.Objects;

/**
 * Ожидающее решение оспаривание карты «+4»: кто её сыграл, какой цвет был активен до неё,
 * какие карты были у него в руке в момент розыгрыша (снимок) и сколько карт грозит взять.
 *
 * @param player        игрок, сыгравший карту
 * @param previousColor активный цвет перед розыгрышем
 * @param hand          рука игрока в момент розыгрыша, без сыгранной карты
 * @param penalty       сколько карт грозит взять следующему игроку
 */
public record Challenge(Player player, Color previousColor, List<Card> hand, int penalty) {

    public Challenge {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(previousColor, "previousColor");
        Objects.requireNonNull(hand, "hand");
        if (penalty <= 0) {
            throw new IllegalArgumentException("Штраф должен быть положительным: " + penalty);
        }
        hand = List.copyOf(hand);
    }

    /**
     * Проверка руки: была ли у игрока карта прежнего цвета. Дикие карты не считаются.
     *
     * @return {@code true}, если «+4» сыграна нечестно
     */
    public boolean hadPreviousColor() {
        return hand.stream().anyMatch(card -> !card.isWild() && card.color() == previousColor);
    }
}