package ru.vsu.cs.semenchenok.uno.core.effect;
import java.util.Objects;

/**
 * Эффект карты как отдельный тип, а не switch по номеру карты.
 * Это функциональный интерфейс: эффекты можно писать лямбдами.
 * Новый эффект добавляется новым классом или лямбдой без правки существующих классов
 * (принцип открытости-закрытости).
 */
@FunctionalInterface
public interface CardEffect {

    /**
     * Применяет эффект к партии.
     *
     * @param context доступные эффекту операции над партией
     */
    void apply(EffectContext context);

    /**
     * Составной эффект: сначала этот, потом {@code next}.
     *
     * @param next эффект, который выполняется после этого
     * @return новый эффект, выполняющий оба по порядку
     */
    default CardEffect andThen(CardEffect next) {
        Objects.requireNonNull(next, "next");
        return context -> {
            apply(context);
            next.apply(context);
        };
    }
}