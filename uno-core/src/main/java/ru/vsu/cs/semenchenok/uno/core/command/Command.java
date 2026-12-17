package ru.vsu.cs.semenchenok.uno.core.command;

import ru.vsu.cs.semenchenok.uno.core.event.GameEvent;
import ru.vsu.cs.semenchenok.uno.core.model.Game;

import java.util.List;
import ru.vsu.cs.semenchenok.uno.core.journal.Move;

/**
 * Паттерн «Команда»: действие игрока как объект.
 * Команды можно складывать в журнал и повторять, на этом строится повтор партии на третьем этапе.
 */
public interface Command {

    /**
     * Выполняет действие над партией.
     *
     * @param game партия, над которой выполняется действие
     * @return события, которые произошли в результате
     * @throws IllegalStateException если действие недопустимо
     */
    List<GameEvent> execute(Game game);
    /**
     * @return описание команды для журнала, по которому её можно собрать заново
     */
    Move toMove();
}