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

    /** Дикая, либо тот же цвет, либо тот же вид (без учёта штрафа). */
    public static final PlayRule MATCH = WILD.or(SAME_COLOR).or(SAME_KIND);

    /** Пока есть накопленный штраф, можно играть только карту того же вида, что и верхняя («+2» на «+2»). */
    public static final PlayRule STACKING = (game, card) ->
            game.pendingPenalty() == 0 || card.kind().equals(game.topCard().kind());

    /** Стандартное правило: совпадение с учётом накопленного штрафа. */
    public static final PlayRule STANDARD = MATCH.and(STACKING);

    private PlayRules() {
    }
}