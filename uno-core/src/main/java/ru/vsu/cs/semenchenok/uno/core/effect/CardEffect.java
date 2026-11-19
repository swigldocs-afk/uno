package ru.vsu.cs.semenchenok.uno.core.effect;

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
}