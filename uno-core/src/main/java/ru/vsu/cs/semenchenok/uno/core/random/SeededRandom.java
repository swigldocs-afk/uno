package ru.vsu.cs.semenchenok.uno.core.random;

import java.util.Random;

/**
 * Генератор с зерном, который считает обращения к себе. По зерну и числу обращений
 * его можно восстановить в том же состоянии, поэтому сохранённая партия продолжается
 * с тех же случайных чисел.
 */
public final class SeededRandom extends Random {

    private final long seed;
    private long calls;

    /**
     * @param seed зерно
     */
    public SeededRandom(long seed) {
        super(seed);
        this.seed = seed;
    }

    /**
     * Создаёт генератор в состоянии «зерно + столько-то обращений».
     *
     * @param seed  зерно
     * @param calls сколько обращений уже было сделано
     * @return генератор, который дальше выдаёт те же числа, что и оригинал
     * @throws IllegalArgumentException если {@code calls} отрицательно
     */
    public static SeededRandom restore(long seed, long calls) {
        if (calls < 0) {
            throw new IllegalArgumentException("Число обращений не может быть отрицательным: " + calls);
        }
        SeededRandom random = new SeededRandom(seed);
        for (long i = 0; i < calls; i++) {
            random.next(1);
        }
        return random;
    }

    @Override
    protected int next(int bits) {
        calls++;
        return super.next(bits);
    }

    public long seed() {
        return seed;
    }

    /**
     * @return сколько раз у генератора запрашивали случайные биты
     */
    public long calls() {
        return calls;
    }
}