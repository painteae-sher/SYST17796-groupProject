package ca.sheridancollege.java.models;

public enum UnoSymbol {
    ZERO("0"), ONE("1"), TWO("2"), THREE("3"), FOUR("4"),
    FIVE("5"), SIX("6"), SEVEN("7"), EIGHT("8"), NINE("9"),
    SKIP("Skip"), REVERSE("Reverse"), DRAW_TWO("Draw Two"),
    WILD("Wild"), WILD_DRAW_FOUR("Wild Draw Four");

    private final String display;

    UnoSymbol(String display) {
        this.display = display;
    }

    public boolean isNumber() {
        return ordinal() <= NINE.ordinal();
    }

    public boolean isAction() {
        return this == SKIP || this == REVERSE || this == DRAW_TWO;
    }

    public boolean isWild() {
        return this == WILD || this == WILD_DRAW_FOUR;
    }

    @Override
    public String toString() {
        return display;
    }
}
