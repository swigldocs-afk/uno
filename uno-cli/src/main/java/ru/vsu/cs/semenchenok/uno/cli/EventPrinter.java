package ru.vsu.cs.semenchenok.uno.cli;

import ru.vsu.cs.semenchenok.uno.core.event.*;
import ru.vsu.cs.semenchenok.uno.core.model.Direction;

import java.io.PrintStream;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Превращает события партии в строки для консоли.
 */
public final class EventPrinter {

    private EventPrinter() {
    }

    /**
     * @param event событие
     * @return текст для показа игроку; для неизвестного события его {@code toString()}
     */
    public static String format(GameEvent event) {
        return switch (event) {
            case GameStarted e -> "Партия началась. Игроки: " + String.join(", ", e.playerNames())
                    + ". Первая карта: " + Texts.card(e.firstCard()) + ". Ходит " + e.firstPlayer() + ".";
            case CardPlayed e -> e.player() + " играет: " + Texts.card(e.card());
            case CardsDrawn e -> e.player() + " берёт карт: " + e.count();
            case PlayerSkipped e -> e.player() + " пропускает ход";
            case DirectionReversed e -> "Направление: "
                    + (e.direction() == Direction.CLOCKWISE ? "по часовой" : "против часовой");
            case ColorChosen e -> e.player() + " выбирает цвет: " + Texts.color(e.color());
            case DeckReshuffled e -> "Колода закончилась, сброс перетасован (карт: " + e.cardCount() + ")";
            case LastCardDeclared e -> e.player() + " объявляет: последняя карта!";
            case LastCardPenalty e -> e.player() + " забыл объявить последнюю карту, штраф: " + e.cards();
            case TurnPassed e -> e.player() + " передаёт ход";
            case GameFinished e -> "Партия окончена. Победил " + e.winner() + ", очков: " + e.points();
            case PenaltyStacked e -> "Штраф копится: " + e.target() + " берёт " + e.total()
                    + " карт или отвечает «+2»";
            case ChallengeOffered e -> e.challenged() + " сыграл «+4». " + e.target()
                    + " может оспорить или взять карт: " + e.penalty();
            case ChallengeDeclined e -> e.player() + " не оспаривает";
            case ChallengeResolved e -> e.challenger() + " оспаривает. Рука " + e.challenged() + ": "
                    + e.revealedHand().stream().map(Texts::card).collect(Collectors.joining(", "))
                    + (e.successful() ? ". Оспаривание верное" : ". Оспаривание неверное");
            case HandsSwapped e -> e.player() + " меняется картами с " + e.other();
            default -> event.toString();
        };
    }

    /**
     * @param out поток вывода
     * @return слушатель, печатающий каждое событие в поток
     */
    public static Consumer<GameEvent> printingTo(PrintStream out) {
        return event -> out.println(format(event));
    }
}