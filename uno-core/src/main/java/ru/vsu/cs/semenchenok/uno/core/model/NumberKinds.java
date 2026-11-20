package ru.vsu.cs.semenchenok.uno.core.model;

import ru.vsu.cs.semenchenok.uno.core.effect.Effects;

/**
 * Виды числовых карт 0-9. Очки равны цифре, эффекта нет.
 */
public final class NumberKinds {

    private static final CardKind[] KINDS = new CardKind[10];

    static {
        for (int digit = 0; digit < KINDS.length; digit++) {
            KINDS[digit] = new CardKind(String.valueOf(digit), digit, false, Effects.NONE);
        }
    }

    private NumberKinds() {
    }

    /**
     * @param digit цифра от 0 до 9
     * @return вид числовой карты с этой цифрой
     * @throws IllegalArgumentException если цифра вне диапазона 0-9
     */
    public static CardKind of(int digit) {
        if (digit < 0 || digit >= KINDS.length) {
            throw new IllegalArgumentException("Цифра должна быть от 0 до 9: " + digit);
        }
        return KINDS[digit];
    }
}