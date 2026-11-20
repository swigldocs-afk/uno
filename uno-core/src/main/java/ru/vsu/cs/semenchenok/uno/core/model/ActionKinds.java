package ru.vsu.cs.semenchenok.uno.core.model;

import ru.vsu.cs.semenchenok.uno.core.effect.Effects;

/**
 * Виды карт с действиями. Эффект берётся из {@link Effects}: вид только связывает
 * идентификатор, очки и эффект. Новая карта добавляется новым видом, этот класс при этом не меняется
 * (виды можно объявлять где угодно).
 */
public final class ActionKinds {

    public static final CardKind SKIP = new CardKind("skip", 20, false, Effects.SKIP);
    public static final CardKind REVERSE = new CardKind("reverse", 20, false, Effects.REVERSE);
    public static final CardKind DRAW_TWO = new CardKind("draw2", 20, false, Effects.DRAW_TWO);
    public static final CardKind WILD = new CardKind("wild", 50, true, Effects.WILD_COLOR);
    public static final CardKind WILD_DRAW_FOUR = new CardKind("wild4", 50, true, Effects.WILD_DRAW_FOUR);

    private ActionKinds() {
    }
}