package ru.vsu.cs.semenchenok.uno.core.effect;

/**
 * Готовые эффекты карт. Каждый из них - обычная лямбда или ссылка на метод контекста.
 */
public final class Effects {

    /** Эффект «ничего не делать» - у числовых карт. */
    public static final CardEffect NONE = context -> { };

    /** Пропуск хода. */
    public static final CardEffect SKIP = EffectContext::skipNext;

    /** Разворот направления. */
    public static final CardEffect REVERSE = EffectContext::reverseDirection;

    /** «Возьми две»: копит штраф, который следующий игрок берёт или перекрывает своей «+2». */
    public static final CardEffect DRAW_TWO = context -> context.stackPenalty(2);

    /** Смена цвета. */
    public static final CardEffect WILD_COLOR = EffectContext::chooseColor;

    /** «Возьми четыре»: смена цвета, затем следующий игрок берёт 4 или оспаривает карту. */
    public static final CardEffect WILD_DRAW_FOUR = WILD_COLOR.andThen(context -> context.offerChallenge(4));

    private Effects() {
    }
}