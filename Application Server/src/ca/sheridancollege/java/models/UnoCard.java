package ca.sheridancollege.java.models;

import ca.sheridancollege.java.models.Card;
import java.util.Objects;

public class UnoCard extends Card {

    private final UnoColor color;
    private final UnoSymbol symbol;

    public UnoCard(UnoColor color, UnoSymbol symbol) {
        if (color == null || symbol == null) {
            throw new IllegalArgumentException("Color and symbol are required");
        }
        if (symbol.isWild() != (color == UnoColor.WILD)) {
            throw new IllegalArgumentException("Wild symbols need the WILD color and vice versa");
        }
        this.color = color;
        this.symbol = symbol;
    }

    public UnoColor getColor() {
        return color;
    }

    public UnoSymbol getSymbol() {
        return symbol;
    }

    public boolean isWild() {
        return symbol.isWild();
    }

    public boolean canPlayOn(UnoCard other) {
        return canPlayOn(other, other.color);
    }

    public boolean canPlayOn(UnoCard other, UnoColor activeColor) {
        return isWild() || color == activeColor || symbol == other.symbol;
    }

    @Override
    public String toString() {
        return isWild() ? symbol.toString() : color + " " + symbol;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UnoCard)) {
            return false;
        }
        UnoCard c = (UnoCard) o;
        return color == c.color && symbol == c.symbol;
    }

    @Override
    public int hashCode() {
        return Objects.hash(color, symbol);
    }
}
