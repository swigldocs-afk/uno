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

    /** «Возьми две». */
    public static final CardEffect DRAW_TWO = context -> context.forceDraw(2);

    /** Смена цвета. */
    public static final CardEffect WILD_COLOR = EffectContext::chooseColor;

    /** «Возьми четыре»: смена цвета и затем взять четыре. */
    public static final CardEffect WILD_DRAW_FOUR = WILD_COLOR.andThen(context -> context.forceDraw(4));

    private Effects() {
    }
}