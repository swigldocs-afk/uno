package ru.vsu.cs.semenchenok.uno.core.effect;

import ru.vsu.cs.semenchenok.uno.core.event.GameEvent;
import ru.vsu.cs.semenchenok.uno.core.model.Player;
import ru.vsu.cs.semenchenok.uno.core.model.Game;

/**
 * То, что эффект карты может делать с партией. Эффект не знает устройства партии,
 * он только просит контекст выполнить действие.
 */
public interface EffectContext {

    /**
     * @return игрок, который сыграл карту
     */
    Player player();

    /**
     * Следующий игрок пропускает ход.
     */
    void skipNext();

    /**
     * Меняет направление хода. В партии на двоих действует как пропуск хода.
     */
    void reverseDirection();

    /**
     * Следующий игрок берёт карты и пропускает ход.
     *
     * @param count сколько карт взять
     */
    void forceDraw(int count);

    /**
     * Делает активным цвет, выбранный игроком при розыгрыше карты.
     *
     * @throws ru.vsu.cs.semenchenok.uno.core.rules.IllegalMoveException если цвет не выбран или выбран WILD
     */

    /**
     * Добавляет карты к накопленному штрафу следующего игрока. Карты выдаются, когда он
     * не сможет ответить, поэтому ход ему не пропускается.
     *
     * @param count на сколько карт увеличить штраф
     */
    void stackPenalty(int count);
    /**
     * Следующий игрок должен принять штраф или оспорить карту (проверить руку игрока).
     * Карты выдаются при решении, поэтому ход пока не пропускается.
     *
     * @param penalty сколько карт грозит взять
     */
    void offerChallenge(int penalty);


    void chooseColor();
    /**
     * Партия, в которой играется карта. Нужна эффектам новых карт, которым требуется больше,
     * чем умеют готовые методы контекста (например, обмен картами с другим игроком).
     *
     * @return партия
     */
    Game game();

    /**
     * Добавляет в результат произвольное событие (нужно эффектам новых карт).
     *
     * @param event событие
     */
    void emit(GameEvent event);
}