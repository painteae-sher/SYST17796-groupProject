package ca.sheridancollege.java.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ca.sheridancollege.java.game.UnoGame;
import ca.sheridancollege.java.models.Card;
import ca.sheridancollege.java.models.Player;
import ca.sheridancollege.java.models.UnoCard;
import ca.sheridancollege.java.models.UnoColor;
import ca.sheridancollege.java.models.UnoPlayer;
import ca.sheridancollege.java.models.UnoSymbol;
import ca.sheridancollege.java.web.controllers.GameStateViewController;
import ca.sheridancollege.java.web.models.GameState;
import ca.sheridancollege.java.web.models.actions.PlayAction;
import ca.sheridancollege.java.web.services.RequestValidator;
import ca.sheridancollege.java.web.services.UnoUtil;

/**
 * The path a player's request takes on the server:
 * PlayAction -> RequestValidator -> UnoUtil -> UnoGame -> GameState (/state).
 *
 * UnoUtil owns one static game for the whole server, so resetGame() puts it
 * back to a known state (2 players, game started, known hands) before each
 * test and whenever a test needs a fresh start.
 */
@DisplayName("Web layer - wild card colour choice")
class WildColorWebLayerTest {

    private static final UnoCard WILD = new UnoCard(UnoColor.WILD, UnoSymbol.WILD);
    private static final UnoCard WILD_DRAW_FOUR = new UnoCard(UnoColor.WILD, UnoSymbol.WILD_DRAW_FOUR);

    private UnoGame game;
    private UnoPlayer active;
    private UnoPlayer waiting;

    // --------------------------------------------------------------- helpers

    private static UnoGame serverGame() throws Exception {
        Field f = UnoUtil.class.getDeclaredField("game");
        f.setAccessible(true);
        return (UnoGame) f.get(null);
    }

    private static UnoCard card(UnoColor colour, UnoSymbol symbol) {
        return new UnoCard(colour, symbol);
    }

    private static void setHand(UnoPlayer player, UnoCard... cards) {
        player.clearHand();
        for (UnoCard c : cards) {
            player.addCard(c);
        }
    }

    private static GameState state() {
        return new GameStateViewController().getPlayer();
    }

    @BeforeEach
    void resetGame() throws Exception {
        game = serverGame();
        game.endGame();
        for (Player p : new ArrayList<>(game.getPlayers())) {
            game.removePlayer(p.getName());
        }
        for (String name : new String[]{"alice", "bob"}) {
            game.addPlayer(name);
            game.setPlayerReady(name, true);
        }
        assertTrue(game.startGame());

        active = game.getCurrentPlayer();
        waiting = (UnoPlayer) game.getPlayers().stream()
                .filter(p -> !p.getName().equals(active.getName()))
                .findFirst().orElseThrow(IllegalStateException::new);

        setHand(active, WILD, WILD_DRAW_FOUR, card(UnoColor.RED, UnoSymbol.FIVE));
        setHand(waiting, card(UnoColor.BLUE, UnoSymbol.SEVEN), card(UnoColor.RED, UnoSymbol.SEVEN),
                card(UnoColor.GREEN, UnoSymbol.TWO));
    }

    // ================================================================== TESTS

    @Test
    @DisplayName("GOOD: a wild with each real colour is accepted, applied, and reported by /state")
    void wildWithEachRealColourIsPlayedAndReportedInState() throws Exception {
        for (UnoColor chosen : UnoColor.standardColors()) {
            resetGame();
            PlayAction action = new PlayAction(active, WILD, chosen);
            assertTrue(RequestValidator.validate(action), "validator refused " + chosen);

            assertTrue(action.execute(), "play refused for " + chosen);

            assertEquals(chosen, UnoUtil.getCurrentColor());
            assertEquals(WILD, UnoUtil.getTopCard());
            assertFalse(active.hasCard(WILD));
            assertEquals(waiting.getName(), UnoUtil.getActivePlayer());

            GameState state = state();
            assertEquals(chosen, state.getCurrent_color(), "/state must show the chosen colour");
            assertEquals(WILD, state.getTop_Card(), "top card is still the wild");
            assertEquals(waiting.getName(), state.getActive_player());
        }

        // wild draw four through the same path
        resetGame();
        setHand(active, WILD_DRAW_FOUR, WILD); // no coloured cards, so legal under strict rules
        int waitingBefore = waiting.getHandSize();
        assertTrue(new PlayAction(active, WILD_DRAW_FOUR, UnoColor.YELLOW).execute());
        assertEquals(UnoColor.YELLOW, UnoUtil.getCurrentColor());
        assertEquals(waitingBefore + 4, waiting.getHandSize());
    }

    @Test
    @DisplayName("BAD: a wild with no colour (or WILD as the colour) is refused, changes nothing, and can be retried")
    void wildWithoutValidColourIsRefusedAndChangesNothing() {
        UnoColor colourBefore = UnoUtil.getCurrentColor();
        UnoCard topBefore = (UnoCard) UnoUtil.getTopCard();

        for (UnoCard wild : new UnoCard[]{WILD, WILD_DRAW_FOUR}) {
            PlayAction noColour = new PlayAction(active, wild, null);
            PlayAction wildColour = new PlayAction(active, wild, UnoColor.WILD);
            assertFalse(RequestValidator.validate(noColour), "validator accepted no colour for " + wild);
            assertFalse(RequestValidator.validate(wildColour), "validator accepted WILD as colour for " + wild);
            assertFalse(noColour.execute());
            assertFalse(wildColour.execute());
        }
        assertFalse(new PlayAction(active, WILD).execute(), "old two-argument form can't play a wild");

        // nothing moved, in the game or in /state
        assertEquals(3, active.getHandSize());
        assertTrue(active.hasCard(WILD) && active.hasCard(WILD_DRAW_FOUR));
        assertEquals(colourBefore, UnoUtil.getCurrentColor());
        assertSame(topBefore, UnoUtil.getTopCard());
        assertEquals(active.getName(), UnoUtil.getActivePlayer());
        assertEquals(colourBefore, state().getCurrent_color());

        // the player can retry with a real colour
        assertTrue(new PlayAction(active, WILD, UnoColor.GREEN).execute());
        assertEquals(UnoColor.GREEN, UnoUtil.getCurrentColor());
    }

    @Test
    @DisplayName("BAD: wrong player, unknown or missing player, missing card, card not held, non-Uno card and an ended game are all refused")
    void invalidRequestsAreRefused() {
        setHand(waiting, WILD, card(UnoColor.RED, UnoSymbol.FIVE));
        UnoColor colourBefore = UnoUtil.getCurrentColor();

        // not the active player's turn, even with a valid colour
        PlayAction outOfTurn = new PlayAction(waiting, WILD, UnoColor.RED);
        assertFalse(RequestValidator.validate(outOfTurn));
        assertFalse(outOfTurn.execute());
        assertTrue(waiting.hasCard(WILD));

        // a player who isn't in the game, and no player at all
        assertFalse(RequestValidator.validate(new PlayAction(new UnoPlayer("mallory"), WILD, UnoColor.RED)));
        assertFalse(RequestValidator.validate(new PlayAction(null, WILD, UnoColor.RED)));
        assertFalse(new PlayAction(null, WILD, UnoColor.RED).execute());
        assertFalse(UnoUtil.playCard(null, WILD, UnoColor.RED));

        // a missing card, a card the player doesn't hold, and something that isn't an UnoCard
        assertFalse(new PlayAction(active, null, UnoColor.RED).execute());
        setHand(active, card(UnoColor.RED, UnoSymbol.FIVE), card(UnoColor.GREEN, UnoSymbol.TWO));
        assertFalse(new PlayAction(active, WILD, UnoColor.BLUE).execute(), "wild not in hand");
        Card notUno = new Card() {
            @Override
            public String toString() {
                return "not an uno card";
            }
        };
        assertFalse(UnoUtil.playCard(active, notUno, UnoColor.RED));

        // none of that changed anything
        assertEquals(colourBefore, UnoUtil.getCurrentColor());
        assertEquals(active.getName(), UnoUtil.getActivePlayer());
        assertEquals(2, active.getHandSize());

        // once the game has ended nothing is valid
        setHand(active, WILD, card(UnoColor.RED, UnoSymbol.FIVE));
        game.endGame();
        assertFalse(RequestValidator.validate(new PlayAction(active, WILD, UnoColor.RED)));
        assertFalse(new PlayAction(active, WILD, UnoColor.RED).execute());
        assertTrue(active.hasCard(WILD));
    }

    @Test
    @DisplayName("BOUNDARY: ordinary cards need no colour (a stray one is ignored); PlayAction and GameState carry the colour correctly")
    void colourIsOptionalForOrdinaryCardsAndTheDataClassesCarryIt() {
        // --- ordinary card: no colour needed, and a stray colour is ignored
        UnoColor current = UnoUtil.getCurrentColor();
        UnoColor stray = current == UnoColor.GREEN ? UnoColor.YELLOW : UnoColor.GREEN;
        UnoCard matching = card(current, UnoSymbol.FIVE);
        setHand(active, matching, card(current, UnoSymbol.NINE));

        assertTrue(RequestValidator.validate(new PlayAction(active, matching, null)));
        assertTrue(RequestValidator.validate(new PlayAction(active, matching, stray)));
        assertTrue(new PlayAction(active, matching, stray).execute());
        assertEquals(current, UnoUtil.getCurrentColor(), "stray colour must not change the colour in play");

        // --- PlayAction keeps the colour it is given; the old two-argument form has none
        assertEquals(UnoColor.BLUE, new PlayAction(active, WILD, UnoColor.BLUE).getChosenColor());
        assertNull(new PlayAction(active, WILD).getChosenColor());

        // --- GameState: current_color sits in its own slot of the all-args constructor
        List<Player> players = new ArrayList<>();
        GameState s = new GameState(true, 7, WILD, UnoColor.GREEN, "alice", 2, "bob", -1, players);
        assertTrue(s.isGame_active());
        assertEquals(7, s.getTurn());
        assertSame(WILD, s.getTop_Card());
        assertEquals(UnoColor.GREEN, s.getCurrent_color());
        assertEquals("alice", s.getActive_player());
        assertEquals(2, s.getPlayer_count());
        assertEquals("bob", s.getWinning_player());
        assertEquals(-1, s.getOrder());
        assertSame(players, s.getPlayers());
        assertNull(new GameState().getCurrent_color(), "an empty GameState has no colour");
    }
}
