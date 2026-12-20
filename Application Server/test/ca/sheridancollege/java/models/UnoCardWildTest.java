package ca.sheridancollege.java.models;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Model-level rules the wild-colour feature depends on:
 * when a wild can be played, how a chosen colour is matched,
 * what a valid wild card looks like, and which colours can be picked.
 */
@DisplayName("Models - wild card rules")
class UnoCardWildTest {

    private static UnoCard card(UnoColor colour, UnoSymbol symbol) {
        return new UnoCard(colour, symbol);
    }

    @Test
    @DisplayName("GOOD: a wild (or wild draw four) can be played on top of any colour")
    void wildCanBePlayedOnAnyColour() {
        UnoCard top = card(UnoColor.RED, UnoSymbol.FIVE);
        for (UnoColor activeColour : UnoColor.values()) {
            assertTrue(card(UnoColor.WILD, UnoSymbol.WILD).canPlayOn(top, activeColour),
                    "wild refused on " + activeColour);
            assertTrue(card(UnoColor.WILD, UnoSymbol.WILD_DRAW_FOUR).canPlayOn(top, activeColour),
                    "wild draw four refused on " + activeColour);
        }
    }

    @Test
    @DisplayName("GOOD + BOUNDARY: after a wild only the chosen colour can follow, and the colour must be passed in explicitly")
    void chosenColourIsTheColourThatMustBeMatched() {
        UnoCard topWild = card(UnoColor.WILD, UnoSymbol.WILD);
        UnoColor chosen = UnoColor.BLUE;

        assertTrue(card(UnoColor.BLUE, UnoSymbol.SEVEN).canPlayOn(topWild, chosen));
        assertFalse(card(UnoColor.RED, UnoSymbol.SEVEN).canPlayOn(topWild, chosen));
        assertFalse(card(UnoColor.GREEN, UnoSymbol.SKIP).canPlayOn(topWild, chosen));
        assertFalse(card(UnoColor.YELLOW, UnoSymbol.ZERO).canPlayOn(topWild, chosen));

        // matching by symbol still works when the colour differs
        assertTrue(card(UnoColor.RED, UnoSymbol.SEVEN)
                .canPlayOn(card(UnoColor.BLUE, UnoSymbol.SEVEN), UnoColor.BLUE));

        // boundary: the one-argument version only sees the wild's own colour (WILD),
        // so it can never match a chosen colour - the engine must use the two-argument one
        assertFalse(card(UnoColor.BLUE, UnoSymbol.SEVEN).canPlayOn(topWild));
    }

    @Test
    @DisplayName("BAD: impossible wild / non-wild card combinations and nulls are rejected")
    void invalidCardsCannotBeBuilt() {
        // a wild symbol can't carry a real colour
        for (UnoColor real : UnoColor.standardColors()) {
            assertThrows(IllegalArgumentException.class, () -> card(real, UnoSymbol.WILD));
            assertThrows(IllegalArgumentException.class, () -> card(real, UnoSymbol.WILD_DRAW_FOUR));
        }
        // a normal symbol can't carry the WILD colour
        assertThrows(IllegalArgumentException.class, () -> card(UnoColor.WILD, UnoSymbol.FIVE));
        assertThrows(IllegalArgumentException.class, () -> card(UnoColor.WILD, UnoSymbol.SKIP));
        // nulls
        assertThrows(IllegalArgumentException.class, () -> new UnoCard(null, UnoSymbol.WILD));
        assertThrows(IllegalArgumentException.class, () -> new UnoCard(UnoColor.WILD, null));

        // and the valid forms do build
        assertTrue(card(UnoColor.WILD, UnoSymbol.WILD).isWild());
        assertTrue(card(UnoColor.WILD, UnoSymbol.WILD_DRAW_FOUR).isWild());
    }

    @Test
    @DisplayName("BOUNDARY: the colour picker offers exactly Red, Green, Blue, Yellow (never WILD) and can't be altered by callers")
    void pickerOffersExactlyTheFourRealColours() {
        UnoColor[] expected = {UnoColor.RED, UnoColor.GREEN, UnoColor.BLUE, UnoColor.YELLOW};
        assertArrayEquals(expected, UnoColor.standardColors());

        UnoColor[] copy = UnoColor.standardColors();
        copy[0] = UnoColor.WILD; // tamper with the returned array
        assertArrayEquals(expected, UnoColor.standardColors());
        assertEquals(4, UnoColor.standardColors().length);
    }
}
