package ca.sheridancollege.java.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ca.sheridancollege.java.models.Player;
import ca.sheridancollege.java.models.UnoCard;
import ca.sheridancollege.java.models.UnoColor;
import ca.sheridancollege.java.models.UnoPlayer;
import ca.sheridancollege.java.models.UnoSymbol;

/**
 * Game-engine behaviour when a wild card is played with a chosen colour.
 * Hands are replaced with known cards after the game starts so every test
 * is deterministic whatever card the game happened to open with.
 */
@DisplayName("Game engine - playing a wild card and choosing its colour")
class UnoGameWildColorTest {

    private static final UnoCard WILD = new UnoCard(UnoColor.WILD, UnoSymbol.WILD);
    private static final UnoCard WILD_DRAW_FOUR = new UnoCard(UnoColor.WILD, UnoSymbol.WILD_DRAW_FOUR);

    private UnoGame game;

    @BeforeEach
    void setUp() {
        game = new UnoGame(new Random(42), true);
    }

    // --------------------------------------------------------------- helpers

    private static UnoCard card(UnoColor colour, UnoSymbol symbol) {
        return new UnoCard(colour, symbol);
    }

    private void startGameWith(String... names) {
        for (String name : names) {
            assertTrue(game.addPlayer(name), "could not add " + name);
            assertTrue(game.setPlayerReady(name, true));
        }
        assertTrue(game.startGame(), "game should start");
    }

    private static void setHand(UnoPlayer player, UnoCard... cards) {
        player.clearHand();
        for (UnoCard c : cards) {
            player.addCard(c);
        }
    }

    private UnoPlayer otherThan(UnoPlayer player) {
        for (Player p : game.getPlayers()) {
            if (!p.getName().equals(player.getName())) {
                return (UnoPlayer) p;
            }
        }
        throw new IllegalStateException("no other player");
    }

    /** Starts a 2-player game on `game` and gives the active player the supplied hand. */
    private UnoPlayer startTwoPlayerGame(UnoCard... activeHand) {
        startGameWith("alice", "bob");
        UnoPlayer active = game.getCurrentPlayer();
        setHand(active, activeHand);
        setHand(otherThan(active),
                card(UnoColor.BLUE, UnoSymbol.SEVEN),
                card(UnoColor.RED, UnoSymbol.SEVEN),
                card(UnoColor.GREEN, UnoSymbol.TWO));
        return active;
    }

    // ================================================================== TESTS

    @Test
    @DisplayName("GOOD: each of the four colours is applied, the wild stays a wild on the pile, and the turn passes")
    void chosenColourIsAppliedWildStaysWildAndTurnPasses() {
        for (UnoColor chosen : UnoColor.standardColors()) {
            game = new UnoGame(new Random(42), true);
            UnoPlayer active = startTwoPlayerGame(WILD, card(UnoColor.RED, UnoSymbol.FIVE));
            UnoPlayer next = otherThan(active);
            int turnBefore = game.getTurnNumber();

            assertTrue(game.playCard(active.getName(), WILD, chosen), "wild refused for " + chosen);

            assertEquals(chosen, game.getCurrentColor());
            assertEquals(WILD, game.getTopCard());
            assertEquals(UnoColor.WILD, game.getTopCard().getColor(), "the card itself is not recoloured");
            assertFalse(active.hasCard(WILD), "wild leaves the hand");
            assertSame(next, game.getCurrentPlayer(), "turn passes");
            assertEquals(turnBefore + 1, game.getTurnNumber());
        }
    }

    @Test
    @DisplayName("GOOD + BOUNDARY: the next player must follow the chosen colour; a wild on a wild re-chooses; choosing the colour already in play is allowed")
    void nextPlayerMustFollowTheChosenColour() {
        // --- the chosen colour is enforced on the next player
        UnoPlayer active = startTwoPlayerGame(WILD, card(UnoColor.RED, UnoSymbol.FIVE));
        UnoPlayer next = otherThan(active);
        UnoCard redSeven = card(UnoColor.RED, UnoSymbol.SEVEN);
        UnoCard greenTwo = card(UnoColor.GREEN, UnoSymbol.TWO);
        UnoCard blueSeven = card(UnoColor.BLUE, UnoSymbol.SEVEN);

        assertTrue(game.playCard(active.getName(), WILD, UnoColor.BLUE));
        assertFalse(game.playCard(next.getName(), redSeven));
        assertFalse(game.playCard(next.getName(), greenTwo));
        assertTrue(next.hasCard(redSeven) && next.hasCard(greenTwo), "refused cards stay in hand");
        assertSame(next, game.getCurrentPlayer(), "still the next player's turn");
        assertTrue(game.playCard(next.getName(), blueSeven));
        assertEquals(UnoColor.BLUE, game.getCurrentColor());

        // --- a wild played on a wild picks a new colour
        game = new UnoGame(new Random(42), true);
        active = startTwoPlayerGame(WILD, card(UnoColor.RED, UnoSymbol.FIVE));
        next = otherThan(active);
        setHand(next, WILD, card(UnoColor.GREEN, UnoSymbol.TWO), card(UnoColor.RED, UnoSymbol.NINE));
        assertTrue(game.playCard(active.getName(), WILD, UnoColor.BLUE));
        assertTrue(game.playCard(next.getName(), WILD, UnoColor.YELLOW));
        assertEquals(UnoColor.YELLOW, game.getCurrentColor());

        // --- boundary: choosing the colour that is already in play
        game = new UnoGame(new Random(42), true);
        active = startTwoPlayerGame(WILD, card(UnoColor.RED, UnoSymbol.FIVE));
        UnoColor alreadyInPlay = game.getCurrentColor();
        assertTrue(game.playCard(active.getName(), WILD, alreadyInPlay));
        assertEquals(alreadyInPlay, game.getCurrentColor());
    }

    @Test
    @DisplayName("BAD: invalid wild plays are refused, change nothing, and the player can then retry correctly")
    void invalidWildPlaysAreRefusedAndChangeNothing() {
        UnoPlayer active = startTwoPlayerGame(WILD, card(UnoColor.RED, UnoSymbol.FIVE));
        UnoPlayer waiting = otherThan(active);
        setHand(waiting, WILD, card(UnoColor.RED, UnoSymbol.FIVE));
        UnoColor colourBefore = game.getCurrentColor();
        UnoCard topBefore = game.getTopCard();

        assertFalse(game.playCard(active.getName(), WILD, UnoColor.WILD), "WILD is not a real colour");
        assertFalse(game.playCard(active.getName(), WILD_DRAW_FOUR, UnoColor.RED), "card not in hand");
        assertFalse(game.playCard(waiting.getName(), WILD, UnoColor.BLUE), "not this player's turn");
        assertFalse(game.playCard("ghost", WILD, UnoColor.RED), "unknown player");
        assertFalse(game.playCard(null, WILD, UnoColor.RED), "null player");
        assertFalse(game.playCard(active.getName(), null, UnoColor.RED), "null card");

        // nothing moved
        assertEquals(colourBefore, game.getCurrentColor());
        assertSame(topBefore, game.getTopCard());
        assertSame(active, game.getCurrentPlayer());
        assertEquals(2, active.getHandSize());
        assertTrue(active.hasCard(WILD) && waiting.hasCard(WILD));

        // before the game starts nothing can be played
        UnoGame lobby = new UnoGame(new Random(1), true);
        lobby.addPlayer("p1");
        lobby.addPlayer("p2");
        lobby.getPlayer("p1").addCard(WILD);
        assertFalse(lobby.playCard("p1", WILD, UnoColor.RED));
        assertNull(lobby.getCurrentColor());

        // the same player can now retry properly
        assertTrue(game.playCard(active.getName(), WILD, UnoColor.YELLOW));
        assertEquals(UnoColor.YELLOW, game.getCurrentColor());

        // after the game has ended nothing can be played
        assertTrue(game.endGame());
        assertFalse(game.playCard(waiting.getName(), WILD, UnoColor.RED));
        assertTrue(waiting.hasCard(WILD));
    }

    @Test
    @DisplayName("BOUNDARY: wild draw four honours the strict rule and the chosen colour; a wild as the last card wins")
    void wildDrawFourAndLastCardBoundaries() {
        // --- strict rule: refused while holding the current colour, whatever colour is chosen
        startGameWith("alice", "bob");
        UnoPlayer active = game.getCurrentPlayer();
        UnoColor current = game.getCurrentColor();
        UnoPlayer next = otherThan(active);
        setHand(active, WILD_DRAW_FOUR, card(current, UnoSymbol.ZERO));
        int nextBefore = next.getHandSize();

        assertFalse(game.playCard(active.getName(), WILD_DRAW_FOUR, UnoColor.BLUE));
        assertEquals(current, game.getCurrentColor());
        assertTrue(active.hasCard(WILD_DRAW_FOUR));
        assertEquals(nextBefore, next.getHandSize(), "no cards dealt for a refused play");

        // --- legal with no cards of the current colour: colour applied, victim draws 4 and is skipped
        game = new UnoGame(new Random(42), true);
        startGameWith("alice", "bob", "carol");
        List<Player> order = game.getTurnSequence(); // [active, victim, afterVictim]
        UnoPlayer drawer = (UnoPlayer) order.get(0);
        UnoPlayer victim = (UnoPlayer) order.get(1);
        UnoPlayer afterVictim = (UnoPlayer) order.get(2);
        setHand(drawer, WILD_DRAW_FOUR, WILD);
        setHand(victim, card(UnoColor.RED, UnoSymbol.ONE), card(UnoColor.BLUE, UnoSymbol.ONE));
        setHand(afterVictim, card(UnoColor.GREEN, UnoSymbol.ONE));

        assertTrue(game.playCard(drawer.getName(), WILD_DRAW_FOUR, UnoColor.YELLOW));
        assertEquals(UnoColor.YELLOW, game.getCurrentColor());
        assertEquals(6, victim.getHandSize());
        assertSame(afterVictim, game.getCurrentPlayer());

        // --- a wild as the very last card wins the game and still records the colour
        game = new UnoGame(new Random(42), true);
        UnoPlayer last = startTwoPlayerGame(WILD);
        assertTrue(game.playCard(last.getName(), WILD, UnoColor.GREEN));
        assertEquals(0, last.getHandSize());
        assertFalse(game.isGameActive());
        assertSame(last, game.getWinningPlayer());
        assertEquals(UnoColor.GREEN, game.getCurrentColor());
    }
}
