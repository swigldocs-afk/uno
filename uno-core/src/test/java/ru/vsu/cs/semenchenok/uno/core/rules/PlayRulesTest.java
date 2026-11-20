package ru.vsu.cs.semenchenok.uno.core.rules;

import org.junit.jupiter.api.Test;
import ru.vsu.cs.semenchenok.uno.core.effect.Effects;
import ru.vsu.cs.semenchenok.uno.core.model.*;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class PlayRulesTest {

    private static final CardKind WILD_KIND = new CardKind("test-wild", 50, true, Effects.NONE);

    private static Card card(Color color, int digit) {
        return new Card(color, NumberKinds.of(digit));
    }

    /** Партия без раздачи: на сброс кладём нужную карту и задаём активный цвет. */
    private static Game gameWithTop(Card top, Color active) {
        Game game = new Game(List.of(new Player("A"), new Player("B")),
                StandartDeck.numberCards(), new Random(1));
        game.discardPile().put(top);
        game.setActiveColor(active);
        return game;
    }

    @Test
    void sameColorIsAllowed() {
        Game game = gameWithTop(card(Color.RED, 5), Color.RED);
        assertTrue(PlayRules.STANDARD.allows(game, card(Color.RED, 9)));
    }

    @Test
    void sameDigitOfAnotherColorIsAllowed() {
        Game game = gameWithTop(card(Color.RED, 5), Color.RED);
        assertTrue(PlayRules.STANDARD.allows(game, card(Color.BLUE, 5)));
    }

    @Test
    void differentColorAndDigitIsRejected() {
        Game game = gameWithTop(card(Color.RED, 5), Color.RED);
        assertFalse(PlayRules.STANDARD.allows(game, card(Color.BLUE, 7)));
    }

    @Test
    void wildCardIsAlwaysAllowed() {
        Game game = gameWithTop(card(Color.RED, 5), Color.RED);
        assertTrue(PlayRules.STANDARD.allows(game, new Card(Color.WILD, WILD_KIND)));
    }

    @Test
    void activeColorOverridesColorOfTopCard() {
        Game game = gameWithTop(card(Color.RED, 5), Color.GREEN);
        assertTrue(PlayRules.STANDARD.allows(game, card(Color.GREEN, 9)));
        assertFalse(PlayRules.STANDARD.allows(game, card(Color.RED, 9)));
    }

    @Test
    void rulesCombineWithAndOrLambdas() {
        PlayRule evenOnly = (game, card) -> card.points() % 2 == 0;
        PlayRule sameColorAndEven = PlayRules.SAME_COLOR.and(evenOnly);
        Game game = gameWithTop(card(Color.RED, 5), Color.RED);
        assertTrue(sameColorAndEven.allows(game, card(Color.RED, 4)));
        assertFalse(sameColorAndEven.allows(game, card(Color.RED, 3)));
        assertFalse(sameColorAndEven.allows(game, card(Color.BLUE, 4)));
    }
}