package ru.vsu.cs.semenchenok.uno.cli;

import ru.vsu.cs.semenchenok.uno.core.model.Card;
import ru.vsu.cs.semenchenok.uno.core.model.Color;

import java.util.Map;

/**
 * Русские названия цветов и карт для вывода.
 */
public final class Texts {

    private static final Map<String, String> KIND_NAMES = Map.of(
            "skip", "пропуск",
            "reverse", "разворот",
            "draw2", "+2",
            "wild", "смена цвета",
            "wild4", "+4",
            "wild4", "+4",
            "swap", "обмен руками");

    private Texts() {
    }

    public static String color(Color color) {
        return switch (color) {
            case RED -> "красный";
            case YELLOW -> "жёлтый";
            case GREEN -> "зелёный";
            case BLUE -> "синий";
            case WILD -> "без цвета";
        };
    }

    /**
     * @param card карта
     * @return название карты; для неизвестного вида показывается его идентификатор
     */
    public static String card(Card card) {
        String kind = KIND_NAMES.getOrDefault(card.kind().id(), card.kind().id());
        return card.isWild() ? kind : color(card.color()) + " " + kind;
    }
}