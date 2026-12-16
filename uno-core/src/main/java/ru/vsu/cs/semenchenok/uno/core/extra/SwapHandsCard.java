package ru.vsu.cs.semenchenok.uno.core.extra;

import ru.vsu.cs.semenchenok.uno.core.effect.CardEffect;
import ru.vsu.cs.semenchenok.uno.core.event.HandsSwapped;
import ru.vsu.cs.semenchenok.uno.core.model.Card;
import ru.vsu.cs.semenchenok.uno.core.model.CardKind;
import ru.vsu.cs.semenchenok.uno.core.model.Color;
import ru.vsu.cs.semenchenok.uno.core.model.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Новая карта «обмен руками». Добавлена без правки существующих классов:
 * эффект это лямбда над {@code EffectContext}, вид карты это обычный {@link CardKind}.
 */
public final class SwapHandsCard {

    /** Игрок меняется руками со следующим по направлению. Если сыграна последняя карта, обмена нет. */
    public static final CardEffect EFFECT = context -> {
        Player me = context.player();
        if (me.hand().isEmpty()) {
            return;
        }
        Player other = context.game().playerAt(1);
        List<Card> mine = List.copyOf(me.hand().cards());
        List<Card> theirs = List.copyOf(other.hand().cards());
        mine.forEach(me.hand()::remove);
        theirs.forEach(other.hand()::remove);
        theirs.forEach(me.hand()::add);
        mine.forEach(other.hand()::add);
        context.emit(new HandsSwapped(me.name(), other.name()));
    };

    public static final CardKind KIND = new CardKind("swap", 40, false, EFFECT);

    private SwapHandsCard() {
    }

    /**
     * @param copiesPerColor сколько карт каждого цвета
     * @return новый список карт «обмен руками», которые можно добавить в колоду
     */
    public static List<Card> cards(int copiesPerColor) {
        List<Card> cards = new ArrayList<>();
        for (Color color : Color.regularColors()) {
            for (int copy = 0; copy < copiesPerColor; copy++) {
                cards.add(new Card(color, KIND));
            }
        }
        return cards;
    }
}