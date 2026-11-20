package ru.vsu.cs.semenchenok.uno.core.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Сброс: сыгранные карты. Верхняя карта - последняя в списке.
 */
public final class DiscardPile {

    private final List<Card> cards = new ArrayList<>();

    /**
     * Кладёт карту сверху.
     *
     * @param card сыгранная карта
     */
    public void put(Card card) {
        cards.add(Objects.requireNonNull(card, "card"));
    }

    /**
     * @return верхняя карта, из сброса она не убирается
     * @throws IllegalStateException если сброс пуст
     */
    public Card top() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("Сброс пуст");
        }
        return cards.get(cards.size() - 1);
    }

    /**
     * Забирает все карты, кроме верхней. Верхняя остаётся, потому что по ней играют дальше.
     * Нужно, когда колода закончилась и сброс надо перетасовать.
     *
     * @return забранные карты (пустой список, если в сбросе не больше одной карты)
     */
    public List<Card> takeAllExceptTop() {
        if (cards.size() <= 1) {
            return new ArrayList<>();
        }
        Card top = cards.remove(cards.size() - 1);
        List<Card> rest = new ArrayList<>(cards);
        cards.clear();
        cards.add(top);
        return rest;
    }

    public int size() {
        return cards.size();
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }

    /**
     * @return неизменяемый вид карт от нижней к верхней
     */
    public List<Card> cards() {
        return Collections.unmodifiableList(cards);
    }
}