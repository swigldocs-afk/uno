package ru.vsu.cs.semenchenok.uno.core.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Рука игрока. Порядок карт - порядок получения.
 */
public final class Hand {

    private final List<Card> cards = new ArrayList<>();

    public void add(Card card) {
        cards.add(Objects.requireNonNull(card, "card"));
    }

    /**
     * Убирает из руки одну карту (если одинаковых несколько, то только одну).
     *
     * @param card карта
     * @throws IllegalArgumentException если такой карты в руке нет
     */
    public void remove(Card card) {
        if (!cards.remove(card)) {
            throw new IllegalArgumentException("Карты нет в руке: " + card);
        }
    }

    public boolean contains(Card card) {
        return cards.contains(card);
    }

    public int size() {
        return cards.size();
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }

    /**
     * @return сумма очков всех карт руки
     */
    public int points() {
        return cards.stream().mapToInt(Card::points).sum();
    }

    /**
     * @param order порядок сортировки
     * @return новый отсортированный список, сама рука не меняется
     */
    public List<Card> sorted(Comparator<Card> order) {
        return cards.stream().sorted(order).toList();
    }

    /**
     * @return неизменяемый вид карт в порядке получения
     */
    public List<Card> cards() {
        return Collections.unmodifiableList(cards);
    }
}