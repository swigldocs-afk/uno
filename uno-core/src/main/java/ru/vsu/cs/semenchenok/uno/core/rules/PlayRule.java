package ru.vsu.cs.semenchenok.uno.core.rules;

import ru.vsu.cs.semenchenok.uno.core.model.Card;
import ru.vsu.cs.semenchenok.uno.core.model.Game;

import java.util.Objects;

/**
 * Правило допустимости: можно ли сыграть карту в текущем состоянии партии.
 * Функциональный интерфейс: правила пишутся лямбдами и комбинируются через {@link #and} и {@link #or}.
 */
@FunctionalInterface
public interface PlayRule {

    /**
     * @param game состояние партии
     * @param card карта, которую собираются сыграть
     * @return {@code true}, если карту можно сыграть
     */
    boolean allows(Game game, Card card);

    /**
     * @param other второе правило
     * @return правило, которое допускает карту, только если её допускают оба
     */
    default PlayRule and(PlayRule other) {
        Objects.requireNonNull(other, "other");
        return (game, card) -> allows(game, card) && other.allows(game, card);
    }

    /**
     * @param other второе правило
     * @return правило, которое допускает карту, если её допускает хотя бы одно из двух
     */
    default PlayRule or(PlayRule other) {
        Objects.requireNonNull(other, "other");
        return (game, card) -> allows(game, card) || other.allows(game, card);
    }
}