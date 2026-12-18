package ru.vsu.cs.semenchenok.uno.core.model;

import ru.vsu.cs.semenchenok.uno.core.effect.Effects;
import ru.vsu.cs.semenchenok.uno.core.event.GameEvent;
import ru.vsu.cs.semenchenok.uno.core.event.GameStarted;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Random;

import ru.vsu.cs.semenchenok.uno.core.event.CardsDrawn;
import ru.vsu.cs.semenchenok.uno.core.event.DeckReshuffled;

/**
 * Состояние партии: игроки, колода, сброс, направление, текущий игрок и активный цвет.
 * <p>
 * Класс ничего не выводит в консоль. Все случайности берутся из одного генератора,
 * который передаётся в конструктор, поэтому одно и то же зерно даёт одну и ту же партию.
 */
public final class Game {

    /** Сколько карт получает каждый игрок при раздаче. */
    public static final int HAND_SIZE = 7;
    public static final int MIN_PLAYERS = 2;
    public static final int MAX_PLAYERS = 10;

    private final List<Player> players;
    private final Deck deck;
    private final DiscardPile discardPile = new DiscardPile();
    private final Random random;

    private Direction direction = Direction.CLOCKWISE;
    private int currentIndex;
    private Color activeColor;
    private boolean started;

    private boolean finished;
    private int pendingPenalty;
    private Challenge pendingChallenge;
    private Player winner;

    /**
     * @param players игроки по порядку хода; от 2 до 10, имена различны
     * @param cards   карты колоды (порядок не важен, при {@link #start()} колода тасуется)
     * @param random  единственный генератор партии
     * @throws IllegalArgumentException если игроков слишком мало или много, имена повторяются
     *                                  или карт не хватает на раздачу и первую карту
     */
    public Game(List<Player> players, Collection<Card> cards, Random random) {
        Objects.requireNonNull(players, "players");
        Objects.requireNonNull(cards, "cards");
        this.random = Objects.requireNonNull(random, "random");
        if (players.size() < MIN_PLAYERS || players.size() > MAX_PLAYERS) {
            throw new IllegalArgumentException(
                    "Игроков должно быть от " + MIN_PLAYERS + " до " + MAX_PLAYERS + ": " + players.size());
        }
        long distinctNames = players.stream().map(Player::name).distinct().count();
        if (distinctNames != players.size()) {
            throw new IllegalArgumentException("Имена игроков должны быть различны");
        }
        if (cards.size() < players.size() * HAND_SIZE + 1) {
            throw new IllegalArgumentException("Карт недостаточно для раздачи: " + cards.size());
        }
        this.players = List.copyOf(players);
        this.deck = new Deck(cards);
    }
    /**
     * Восстанавливает партию из сохранённого состояния. Раздачу не повторяет.
     *
     * @param players        игроки с уже заполненными руками, по порядку хода
     * @param deckCards      колода от нижней карты к верхней
     * @param discardCards   сброс от нижней карты к верхней
     * @param random         генератор в нужном состоянии
     * @param direction      направление
     * @param currentIndex   индекс игрока, чей ход
     * @param activeColor    активный цвет (до начала партии {@code null})
     * @param started        партия начата
     * @param finished       партия завершена
     * @param winner         победитель или {@code null}
     * @param pendingPenalty накопленный штраф
     * @param challenge      ожидающее оспаривание или {@code null}
     * @return партия в сохранённом состоянии
     * @throws IllegalArgumentException если данные противоречивы
     */
    public static Game restore(List<Player> players, List<Card> deckCards, List<Card> discardCards,
                               Random random, Direction direction, int currentIndex, Color activeColor,
                               boolean started, boolean finished, Player winner,
                               int pendingPenalty, Challenge challenge) {
        Objects.requireNonNull(players, "players");
        Objects.requireNonNull(direction, "direction");
        if (players.size() < MIN_PLAYERS || players.size() > MAX_PLAYERS) {
            throw new IllegalArgumentException("Игроков должно быть от " + MIN_PLAYERS + " до " + MAX_PLAYERS);
        }
        if (players.stream().map(Player::name).distinct().count() != players.size()) {
            throw new IllegalArgumentException("Имена игроков должны быть различны");
        }
        if (currentIndex < 0 || currentIndex >= players.size()) {
            throw new IllegalArgumentException("Индекс текущего игрока вне диапазона: " + currentIndex);
        }
        if (winner != null && !players.contains(winner)) {
            throw new IllegalArgumentException("Победитель не участвует в партии");
        }
        if (pendingPenalty < 0) {
            throw new IllegalArgumentException("Штраф не может быть отрицательным: " + pendingPenalty);
        }
        Game game = new Game(players, new Deck(deckCards), Objects.requireNonNull(random, "random"));
        game.direction = direction;
        game.currentIndex = currentIndex;
        game.activeColor = activeColor;
        game.started = started;
        game.finished = finished;
        game.winner = winner;
        game.pendingPenalty = pendingPenalty;
        game.pendingChallenge = challenge;
        discardCards.forEach(game.discardPile::put);
        return game;
    }
    /**
     * Начинает партию: тасует колоду, раздаёт по {@value #HAND_SIZE} карт по кругу
     * и открывает первую карту сброса. Первой открывается обычная числовая карта,
     * дикие карты и карты с эффектами откладываются и возвращаются в колоду.
     * Первым ходит игрок с индексом 0.
     * <p>
     * Если в колоде не нашлось числовой карты, бросается исключение, и партию после этого использовать нельзя.
     *
     * @return события начала партии
     * @throws IllegalStateException если партия уже начата или нет подходящей стартовой карты
     */
    public List<GameEvent> start() {
        if (started) {
            throw new IllegalStateException("Партия уже начата");
        }
        deck.shuffle(random);
        for (int round = 0; round < HAND_SIZE; round++) {
            for (Player player : players) {
                player.hand().add(deck.draw());
            }
        }
        List<Card> skipped = new ArrayList<>();
        Card first = null;
        while (first == null) {
            if (deck.isEmpty()) {
                throw new IllegalStateException("В колоде нет числовой карты для начала партии");
            }
            Card candidate = deck.draw();
            if (isPlain(candidate)) {
                first = candidate;
            } else {
                skipped.add(candidate);
            }
        }
        if (!skipped.isEmpty()) {
            deck.addAll(skipped);
            deck.shuffle(random);
        }
        discardPile.put(first);
        activeColor = first.color();
        started = true;
        return List.of(new GameStarted(
                players.stream().map(Player::name).toList(), first, currentPlayer().name()));
    }

    /** Обычная карта: не дикая и без эффекта. */
    private static boolean isPlain(Card card) {
        return !card.isWild() && card.kind().effect() == Effects.NONE;
    }

    /**
     * @return игроки по порядку хода (неизменяемый список)
     */
    public List<Player> players() {
        return players;
    }

    /**
     * @return игрок, чей сейчас ход
     */
    public Player currentPlayer() {
        return players.get(currentIndex);
    }

    /**
     * @return игрок, который будет ходить следующим при текущем направлении; ход при этом не передаётся
     */
    public Player nextPlayer() {
        return players.get(indexAfter());
    }

    /**
     * Передаёт ход следующему игроку по текущему направлению.
     *
     * @return игрок, которому перешёл ход
     */
    public Player advance() {
        currentIndex = indexAfter();
        return currentPlayer();
    }

    private int indexAfter() {
        return Math.floorMod(currentIndex + direction.step(), players.size());
    }

    /**
     * @param offset на сколько шагов от текущего игрока смотреть, по текущему направлению
     * @return игрок на этом расстоянии (0 - текущий)
     */
    public Player playerAt(int offset) {
        return players.get(Math.floorMod(currentIndex + direction.step() * offset, players.size()));
    }

    /**
     * Передаёт ход сразу на несколько игроков вперёд (нужно, когда кого-то пропустили).
     *
     * @param steps число шагов, не отрицательное
     * @throws IllegalArgumentException если шагов меньше нуля
     */
    public void advanceBy(int steps) {
        if (steps < 0) {
            throw new IllegalArgumentException("Число шагов не может быть отрицательным: " + steps);
        }
        currentIndex = Math.floorMod(currentIndex + direction.step() * steps, players.size());
    }

    /**
     * Выдаёт игроку карты из колоды. Если колода кончилась, сброс (кроме верхней карты) тасуется
     * и становится новой колодой. Если карт больше нет совсем, выдаётся сколько получилось.
     *
     * @param player игрок
     * @param count  сколько карт нужно
     * @param events список, в который добавляются события добора и перетасовки
     * @return сколько карт реально выдано
     * @throws IllegalArgumentException если {@code count} отрицательный
     */
    public int giveCards(Player player, int count, List<GameEvent> events) {
        if (count < 0) {
            throw new IllegalArgumentException("Число карт не может быть отрицательным: " + count);
        }
        int given = 0;
        while (given < count) {
            if (deck.isEmpty() && !refillDeckFromDiscard(events)) {
                break;
            }
            player.hand().add(deck.draw());
            given++;
        }
        if (given > 0) {
            events.add(new CardsDrawn(player.name(), given));
        }
        return given;
    }

    private boolean refillDeckFromDiscard(List<GameEvent> events) {
        List<Card> rest = discardPile.takeAllExceptTop();
        if (rest.isEmpty()) {
            return false;
        }
        deck.addAll(rest);
        deck.shuffle(random);
        events.add(new DeckReshuffled(rest.size()));
        return true;
    }

    public Direction direction() {
        return direction;
    }

    /**
     * Меняет направление хода на противоположное.
     */
    public void reverseDirection() {
        direction = direction.reversed();
    }

    /**
     * @return цвет, по которому сейчас нужно играть (после дикой карты это выбранный цвет)
     */
    public Color activeColor() {
        return activeColor;
    }

    /**
     * @param color новый активный цвет; обычный цвет, не {@link Color#WILD}
     * @throws IllegalArgumentException если передан {@link Color#WILD}
     */
    public void setActiveColor(Color color) {
        Objects.requireNonNull(color, "color");
        if (color.isWild()) {
            throw new IllegalArgumentException("Активным цветом не может быть WILD");
        }
        this.activeColor = color;
    }

    public Deck deck() {
        return deck;
    }

    public DiscardPile discardPile() {
        return discardPile;
    }

    /**
     * @return верхняя карта сброса
     */
    public Card topCard() {
        return discardPile.top();
    }

    /**
     * @return генератор партии, чтобы все случайности шли из одного источника
     */
    public Random random() {
        return random;
    }

    /**
     * Завершает партию.
     *
     * @param winner победитель, игрок этой партии
     * @throws IllegalStateException    если партия не начата или уже завершена
     * @throws IllegalArgumentException если игрок не участвует в партии
     */
    public void finish(Player winner) {
        Objects.requireNonNull(winner, "winner");
        if (!started) {
            throw new IllegalStateException("Партия не начата");
        }
        if (finished) {
            throw new IllegalStateException("Партия уже завершена");
        }
        if (!players.contains(winner)) {
            throw new IllegalArgumentException("Игрок не участвует в партии: " + winner);
        }
        this.winner = winner;
        this.finished = true;
    }

    public boolean isFinished() {
        return finished;
    }

    /**
     * @return победитель или {@code null}, если партия не завершена
     */
    public Player winner() {
        return winner;
    }

    /**
     * @return сколько карт должен взять следующий игрок, если не сможет ответить (0, если штрафа нет)
     */
    public int pendingPenalty() {
        return pendingPenalty;
    }

    /**
     * Увеличивает накопленный штраф.
     *
     * @param count на сколько карт, положительное число
     * @return новый размер штрафа
     * @throws IllegalArgumentException если {@code count} не положительный
     */
    public int addPendingPenalty(int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("Штраф должен быть положительным: " + count);
        }
        pendingPenalty += count;
        return pendingPenalty;
    }

    /**
     * Забирает накопленный штраф и обнуляет его.
     *
     * @return размер штрафа (0, если его не было)
     */
    public int takePendingPenalty() {
        int taken = pendingPenalty;
        pendingPenalty = 0;
        return taken;
    }

    /**
     * @return оспаривание, ожидающее решения следующего игрока, или {@code null}, если его нет
     */
    public Challenge pendingChallenge() {
        return pendingChallenge;
    }

    /**
     * Открывает оспаривание: следующий игрок должен принять решение.
     *
     * @param challenge описание оспариваемой карты
     * @throws IllegalStateException если предыдущее оспаривание ещё не разрешено
     */
    public void openChallenge(Challenge challenge) {
        Objects.requireNonNull(challenge, "challenge");
        if (pendingChallenge != null) {
            throw new IllegalStateException("Предыдущее оспаривание ещё не разрешено");
        }
        pendingChallenge = challenge;
    }

    /**
     * Забирает ожидающее оспаривание и снимает его.
     *
     * @return оспаривание или {@code null}, если его не было
     */
    public Challenge takeChallenge() {
        Challenge taken = pendingChallenge;
        pendingChallenge = null;
        return taken;
    }

    public boolean isStarted() {
        return started;
    }
}