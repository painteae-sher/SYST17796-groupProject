package ca.sheridancollege.java.models;

import ca.sheridancollege.java.models.GroupOfCards;
import java.util.Collection;
import java.util.Collections;
import java.util.Random;

public class Deck extends GroupOfCards {

    public static final int STANDARD_SIZE = 108;

    private final Random random;

    public Deck() {
        this(new Random());
    }

    public Deck(Random random) {
        super(STANDARD_SIZE);
        this.random = random;
        build();
    }

    private void build() {
        for (UnoColor color : UnoColor.standardColors()) {
            getCards().add(new UnoCard(color, UnoSymbol.ZERO));
            for (UnoSymbol symbol : UnoSymbol.values()) {
                if (symbol.isWild() || symbol == UnoSymbol.ZERO) {
                    continue;
                }
                getCards().add(new UnoCard(color, symbol));
                getCards().add(new UnoCard(color, symbol));
            }
        }
        for (int i = 0; i < 4; i++) {
            getCards().add(new UnoCard(UnoColor.WILD, UnoSymbol.WILD));
            getCards().add(new UnoCard(UnoColor.WILD, UnoSymbol.WILD_DRAW_FOUR));
        }
    }

    @Override
    public void shuffle() {
        Collections.shuffle(getCards(), random);
    }

    public UnoCard draw() {
        if (isEmpty()) {
            throw new IllegalStateException("The deck is empty");
        }
        return (UnoCard) getCards().remove(getCards().size() - 1);
    }

    public void addAll(Collection<? extends UnoCard> cards) {
        getCards().addAll(cards);
    }

    public int size() {
        return getCards().size();
    }

    public boolean isEmpty() {
        return getCards().isEmpty();
    }
}
