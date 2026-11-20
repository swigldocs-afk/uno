package ru.vsu.cs.semenchenok.uno.core.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Состав стандартной колоды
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

    /**
     * Карты с действиями: в каждом из четырёх цветов по две «пропуск», «разворот» и «возьми две»,
     * плюс четыре «смена цвета» и четыре «возьми четыре». Всего 32 карты.
     *
     * @return новый изменяемый список карт
     */
    public static List<Card> actionCards() {
        List<Card> cards = new ArrayList<>();
        for (Color color : Color.regularColors()) {
            for (int copy = 0; copy < 2; copy++) {
                cards.add(new Card(color, ActionKinds.SKIP));
                cards.add(new Card(color, ActionKinds.REVERSE));
                cards.add(new Card(color, ActionKinds.DRAW_TWO));
            }
        }
        for (int copy = 0; copy < 4; copy++) {
            cards.add(new Card(Color.WILD, ActionKinds.WILD));
            cards.add(new Card(Color.WILD, ActionKinds.WILD_DRAW_FOUR));
        }
        return cards;
    }

    /**
     * @return полная колода из 108 карт: числовые и карты с действиями, не перемешанная
     */
    public static List<Card> fullDeck() {
        List<Card> cards = numberCards();
        cards.addAll(actionCards());
        return cards;
    }

}