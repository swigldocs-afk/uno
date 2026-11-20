package ru.vsu.cs.semenchenok.uno.core.model;

import java.util.Objects;

/**
 * Карта: цвет и вид. Неизменяема. Равна другой карте, если совпадают цвет и вид.
 * <p>
 * Дикая карта (вид с признаком wild) обязана иметь цвет {@link Color#WILD},
 * а обычная - любой цвет, кроме него.
 *
 * @param color цвет карты
 * @param kind  вид карты
 */
public record Card(Color color, CardKind kind) {

    public Card {
        Objects.requireNonNull(color, "color");
        Objects.requireNonNull(kind, "kind");
        if (kind.wild() != color.isWild()) {
            throw new IllegalArgumentException(
                    "Вид " + kind + " и цвет " + color + " несовместимы: дикая карта должна быть WILD, остальные нет");
        }
    }

    /**
     * @return очки за эту карту
     */
    public int points() {
        return kind.points();
    }

    /**
     * @return {@code true}, если карта дикая
     */
    public boolean isWild() {
        return kind.wild();
    }

    @Override
    public String toString() {
        return color + " " + kind;
    }
}