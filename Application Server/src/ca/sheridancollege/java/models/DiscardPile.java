package ca.sheridancollege.java.models;

import ca.sheridancollege.java.models.Card;
import ca.sheridancollege.java.models.GroupOfCards;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DiscardPile extends GroupOfCards {

    public DiscardPile() {
        super(Deck.STANDARD_SIZE);
    }

    public void push(UnoCard card) {
        getCards().add(card);
    }

    public UnoCard peek() {
        return isEmpty() ? null : (UnoCard) getCards().get(getCards().size() - 1);
    }

    public int size() {
        return getCards().size();
    }

    public boolean isEmpty() {
        return getCards().isEmpty();
    }

    public void clear() {
        getCards().clear();
    }

    public List<UnoCard> takeAllButTop() {
        List<UnoCard> taken = new ArrayList<>();
        while (getCards().size() > 1) {
            taken.add((UnoCard) getCards().remove(0));
        }
        return taken;
    }

    public List<UnoCard> asList() {
        List<UnoCard> copy = new ArrayList<>();
        for (Card c : getCards()) {
            copy.add((UnoCard) c);
        }
        return Collections.unmodifiableList(copy);
    }
}
