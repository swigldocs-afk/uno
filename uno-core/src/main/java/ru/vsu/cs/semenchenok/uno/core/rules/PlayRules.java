package ru.vsu.cs.semenchenok.uno.core.rules;

/**
 * Готовые правила допустимости хода.
 */
public final class PlayRules {

    /** Дикую карту можно сыграть всегда. */
    public static final PlayRule WILD = (game, card) -> card.isWild();

    /** Цвет карты совпадает с активным цветом (после дикой карты это выбранный цвет). */
    public static final PlayRule SAME_COLOR = (game, card) -> card.color() == game.activeColor();

    /** Вид карты совпадает с видом верхней карты сброса (цифра на цифру, пропуск на пропуск и т.д.). */
    public static final PlayRule SAME_KIND = (game, card) -> card.kind().equals(game.topCard().kind());

    /** Стандартное правило: дикая, либо тот же цвет, либо тот же вид. */
    public static final PlayRule STANDARD = WILD.or(SAME_COLOR).or(SAME_KIND);

    private PlayRules() {
    }
}