package ca.sheridancollege.java.models;

import ca.sheridancollege.java.models.Player;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class UnoPlayer extends Player {

    private final List<UnoCard> hand = new ArrayList<>();
    private boolean ready;
    private boolean calledUno;

    public UnoPlayer(String username) {
        super(username);
    }

    public String getUsername() {
        return getName();
    }

    public List<UnoCard> getHand() {
        return Collections.unmodifiableList(new ArrayList<>(hand));
    }

    public int getHandSize() {
        return hand.size();
    }

    public boolean isReady() {
        return ready;
    }

    public boolean hasCalledUno() {
        return calledUno;
    }

    public boolean hasCard(UnoCard card) {
        for(UnoCard c : hand) {
        	if(c.equals(card)) return true;
        }
        return false;
    }

    public void addCard(UnoCard card) {
        hand.add(card);
    }

    public boolean removeCard(UnoCard card) {
        return hand.remove(card);
    }

    public void clearHand() {
        hand.clear();
    }

    public void setReady(boolean ready) {
        this.ready = ready;
    }

    public void setCalledUno(boolean calledUno) {
        this.calledUno = calledUno;
    }

    @Override
    public void play() {
        // Turns are driven through UnoGame, so there is nothing to do here.
    }

    @Override
    public String toString() {
        return getUsername() + " (" + hand.size() + " cards)";
    }
}
