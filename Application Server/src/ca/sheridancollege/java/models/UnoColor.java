package ca.sheridancollege.java.models;

public enum UnoColor {
    RED, GREEN, BLUE, YELLOW, WILD;

    private static final UnoColor[] STANDARD = {RED, GREEN, BLUE, YELLOW};

    public static UnoColor[] standardColors() {
        return STANDARD.clone();
    }

    @Override
    public String toString() {
        String n = name();
        return n.charAt(0) + n.substring(1).toLowerCase();
    }
}
