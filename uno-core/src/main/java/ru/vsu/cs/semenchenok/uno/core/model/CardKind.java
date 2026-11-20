package ru.vsu.cs.semenchenok.uno.core.model;

import ru.vsu.cs.semenchenok.uno.core.effect.CardEffect;

import java.util.Objects;

/**
 * Вид карты: что это за карта, сколько она стоит в очках и какой у неё эффект.
 * <p>
 * Эффект хранится как отдельный объект, а не вычисляется по номеру карты.
 * Поэтому новая карта - это новый {@code CardKind}, существующие классы не меняются.
 * Два вида равны, если равны их идентификаторы.
 */
public final class CardKind {

    private final String id;
    private final int points;
    private final boolean wild;
    private final CardEffect effect;

    /**
     * @param id     уникальный идентификатор вида (например, "7" или "skip")
     * @param points очки за карту при подсчёте в конце партии, не отрицательные
     * @param wild   {@code true} для диких карт, которые не имеют цвета
     * @param effect эффект, применяемый при розыгрыше карты
     */
    public CardKind(String id, int points, boolean wild, CardEffect effect) {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(effect, "effect");
        if (id.isBlank()) {
            throw new IllegalArgumentException("Идентификатор вида карты не может быть пустым");
        }
        if (points < 0) {
            throw new IllegalArgumentException("Очки не могут быть отрицательными: " + points);
        }
        this.id = id;
        this.points = points;
        this.wild = wild;
        this.effect = effect;
    }

    public String id() {
        return id;
    }

    public int points() {
        return points;
    }

    public boolean wild() {
        return wild;
    }

    public CardEffect effect() {
        return effect;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof CardKind other && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return id;
    }
}