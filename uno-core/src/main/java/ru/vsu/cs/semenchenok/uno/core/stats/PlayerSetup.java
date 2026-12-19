package ru.vsu.cs.semenchenok.uno.core.stats;

import ru.vsu.cs.semenchenok.uno.core.control.PlayerController;

import java.util.Objects;
import java.util.function.LongFunction;

/**
 * Описание игрока серии: имя и фабрика контроллера. Фабрика получает зерно партии и на каждую партию
 * создаёт нового контроллера, поэтому состояние бота (например, его генератор) не делится между партиями.
 *
 * @param name       имя игрока
 * @param controller фабрика контроллера по зерну партии
 */
public record PlayerSetup(String name, LongFunction<PlayerController> controller) {

    public PlayerSetup {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(controller, "controller");
    }
}
