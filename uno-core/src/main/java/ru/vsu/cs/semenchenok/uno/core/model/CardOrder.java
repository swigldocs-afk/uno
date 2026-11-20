package ru.vsu.cs.semenchenok.uno.core.model;

import java.util.Comparator;

/**
 * Готовые порядки сортировки карт.
 */
public final class CardOrder {

    /** Сначала по цвету (в порядке объявления в {@link Color}), затем по очкам, затем по идентификатору вида. */
    public static final Comparator<Card> BY_COLOR_THEN_POINTS =
            Comparator.comparing(Card::color)
                    .thenComparingInt(Card::points)
                    .thenComparing(card -> card.kind().id());

    private CardOrder() {
    }
}