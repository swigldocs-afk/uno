package ru.vsu.cs.semenchenok.uno.core.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Состав стандартной колоды. Пока только числовые карты, остальные добавим вместе с эффектами.
 */
public final class StandartDeck {

    private StandartDeck() {
    }

    /**
     * Числовые карты стандартной колоды: в каждом из четырёх цветов один ноль и по две карты 1-9,
     * всего 76 карт. Порядок фиксирован (не перемешан).
     *
     * @return новый изменяемый список карт
     */
    public static List<Card> numberCards() {
        List<Card> cards = new ArrayList<>();
        for (Color color : Color.regularColors()) {
            cards.add(new Card(color, NumberKinds.of(0)));
            for (int digit = 1; digit <= 9; digit++) {
                cards.add(new Card(color, NumberKinds.of(digit)));
                cards.add(new Card(color, NumberKinds.of(digit)));
            }
        }
        return cards;
    }
}