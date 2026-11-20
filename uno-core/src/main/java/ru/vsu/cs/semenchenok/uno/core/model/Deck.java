package ru.vsu.cs.semenchenok.uno.core.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Колода: карты, из которых игроки берут. Верхняя карта - последняя в списке.
 * <p>
 * Генератор случайных чисел колода не создаёт, а получает снаружи. Благодаря этому
 * все случайности партии идут из одного генератора с заданным зерном.
 */
public final class Deck {

    private final List<Card> cards;

    /**
     * @param cards начальный набор карт; порядок сохраняется, последняя карта будет верхней
     */
    public Deck(Collection<Card> cards) {
        this.cards = new ArrayList<>(Objects.requireNonNull(cards, "cards"));
    }

    /**
     * Перемешивает колоду. Один и тот же порядок карт и одно и то же зерно дают один и тот же результат.
     *
     * @param random единственный генератор партии
     */
    public void shuffle(Random random) {
        Collections.shuffle(cards, Objects.requireNonNull(random, "random"));
    }

    /**
     * Берёт верхнюю карту.
     *
     * @return верхняя карта, она убирается из колоды
     * @throws IllegalStateException если колода пуста
     */
    public Card draw() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("Колода пуста");
        }
        return cards.remove(cards.size() - 1);
    }

    /**
     * Кладёт карты поверх колоды (например, перетасованный сброс), последняя из переданных станет верхней.
     *
     * @param more добавляемые карты
     */
    public void addAll(Collection<Card> more) {
        cards.addAll(Objects.requireNonNull(more, "more"));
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