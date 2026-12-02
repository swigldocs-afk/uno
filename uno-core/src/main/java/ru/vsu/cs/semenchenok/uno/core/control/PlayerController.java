package ru.vsu.cs.semenchenok.uno.core.control;

import ru.vsu.cs.semenchenok.uno.core.command.Command;
import ru.vsu.cs.semenchenok.uno.core.model.Game;
import ru.vsu.cs.semenchenok.uno.core.model.Player;

/**
 * Паттерн «Стратегия»: кто и как выбирает ход. Человек, простой бот и более умные боты
 * реализуют один и тот же интерфейс, поэтому партия не знает, кто за столом.
 */
@FunctionalInterface
public interface PlayerController {

    /**
     * @param game   состояние партии
     * @param player игрок, чей сейчас ход
     * @return команда, которую игрок хочет выполнить
     */
    Command chooseMove(Game game, Player player);
}