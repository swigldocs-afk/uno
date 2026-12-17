package ru.vsu.cs.semenchenok.uno.core.journal;

import ru.vsu.cs.semenchenok.uno.core.model.Card;
import ru.vsu.cs.semenchenok.uno.core.model.Color;

import java.util.Objects;

/**
 * Один ход в журнале: данные, из которых можно заново собрать команду.
 *
 * @param player           имя игрока
 * @param type             вид хода
 * @param card             сыгранная карта (только для {@link MoveType#PLAY})
 * @param chosenColor      выбранный цвет дикой карты или {@code null}
 * @param declaresLastCard объявлена ли последняя карта (только для {@link MoveType#PLAY})
 */
public record Move(String player, MoveType type, Card card, Color chosenColor, boolean declaresLastCard) {

    public Move {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(type, "type");
        if (type == MoveType.PLAY && card == null) {
            throw new IllegalArgumentException("Для хода PLAY нужна карта");
        }
    }
}