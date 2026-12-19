package ca.sheridancollege.java.models;

import java.util.Objects;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UnoCard extends Card {

    private UnoColor color;
    private UnoSymbol symbol;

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
        boolean toReturn = (isWild() && c.isWild())?symbol == c.symbol:color == c.color && symbol == c.symbol;
        return toReturn;
    }

    @Override
    public int hashCode() {
        return Objects.hash(color, symbol);
    }
}
