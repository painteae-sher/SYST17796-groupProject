package ca.sheridancollege.java.game;

import ca.sheridancollege.java.game.Game;
import ca.sheridancollege.java.game.Game;
import ca.sheridancollege.java.game.Game;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import ca.sheridancollege.java.models.Card;
import ca.sheridancollege.java.models.Deck;
import ca.sheridancollege.java.models.DiscardPile;
import ca.sheridancollege.java.models.Player;
import ca.sheridancollege.java.models.UnoCard;
import ca.sheridancollege.java.models.UnoColor;
import ca.sheridancollege.java.models.UnoPlayer;
import ca.sheridancollege.java.models.UnoSymbol;

public class UnoGame extends Game {

    public static final int MIN_PLAYERS = 2;
    public static final int MAX_PLAYERS = 4;
    public static final int STARTING_HAND_SIZE = 7;

    private final Map<String, UnoPlayer> players = new LinkedHashMap<>();
    private final List<UnoPlayer> turnList = new ArrayList<>();
    private final DiscardPile discardPile = new DiscardPile();
    private final Random random;
    private final boolean strictWildDrawFour;

    private Deck deck;
    private UnoCard topCard;
    private UnoColor currentColor;
    private int direction = 1;
    private int turnNumber;
    private int currentIndex;
    private boolean active;
    private UnoPlayer winner;
    private UnoPlayer unoVulnerable;
    private UnoCard drawnCard;

    public UnoGame() {
        this(new Random(), false);
    }

    public UnoGame(Random random, boolean strictWildDrawFour) {
        super("Uno");
        this.random = random;
        this.strictWildDrawFour = strictWildDrawFour;
        this.deck = new Deck(random);
    }

    // ---------------------------------------------------------------- lobby

    public synchronized boolean addPlayer(String username) {
        if (active || username == null || username.trim().isEmpty()
                || players.containsKey(username) || players.size() >= MAX_PLAYERS) {
            return false;
        }
        UnoPlayer p = new UnoPlayer(username);
        players.put(username, p);
        turnList.add(p);
        return true;
    }

    public synchronized boolean removePlayer(String username) {
        UnoPlayer p = players.get(username);
        if (p == null) {
            return false;
        }
        int idx = turnList.indexOf(p);
        players.remove(username);
        turnList.remove(idx);
        if (unoVulnerable == p) {
            unoVulnerable = null;
        }
        if (!active) {
            return true;
        }

        deck.addAll(p.getHand());
        deck.shuffle();
        p.clearHand();

        if (turnList.size() < MIN_PLAYERS) {
            finishGame(turnList.isEmpty() ? null : turnList.get(0));
            return true;
        }
        if (idx < currentIndex) {
            currentIndex--;
        } else if (idx == currentIndex) {
            drawnCard = null;
            if (direction == 1) {
                currentIndex %= turnList.size();
            } else {
                currentIndex = Math.floorMod(currentIndex - 1, turnList.size());
            }
        }
        return true;
    }

    public synchronized boolean setPlayerReady(String username, boolean isReady) {
        UnoPlayer p = players.get(username);
        if (active || p == null) {
            return false;
        }
        p.setReady(isReady);
        return true;
    }

    // ----------------------------------------------------------- game flow

    public synchronized boolean startGame() {
        if (active || turnList.size() < MIN_PLAYERS) {
            return false;
        }
        for (UnoPlayer p : turnList) {
            if (!p.isReady()) {
                return false;
            }
        }

        deck = new Deck(random);
        deck.shuffle();
        discardPile.clear();
        winner = null;
        unoVulnerable = null;
        drawnCard = null;
        direction = 1;
        currentIndex = 0;
        turnNumber = 1;

        for (UnoPlayer p : turnList) {
            p.clearHand();
            p.setCalledUno(false);
        }
        for (int i = 0; i < STARTING_HAND_SIZE; i++) {
            for (UnoPlayer p : turnList) {
                p.addCard(deck.draw());
            }
        }

        UnoCard first = deck.draw();
        while (first.isWild()) {
            List<UnoCard> back = new ArrayList<>();
            back.add(first);
            deck.addAll(back);
            deck.shuffle();
            first = deck.draw();
        }
        discardPile.push(first);
        topCard = first;
        currentColor = first.getColor();
        active = true;

        switch (first.getSymbol()) {
            case SKIP:
                advance(1);
                break;
            case REVERSE:
                direction = -1;
                if (turnList.size() == 2) {
                    advance(1);
                }
                break;
            case DRAW_TWO:
                giveCards(turnList.get(0), 2);
                advance(1);
                break;
            default:
                break;
        }
        return true;
    }

    public synchronized boolean endGame() {
        if (!active) {
            return false;
        }
        finishGame(null);
        return true;
    }

    public synchronized boolean playCard(String username, UnoCard card) {
        return playCard(username, card, null);
    }

    public synchronized boolean playCard(String username, UnoCard card, UnoColor chosenColor) {
        UnoPlayer p = players.get(username);
        if (!active || p == null || card == null || p != currentPlayerInternal()) {
            return false;
        }
        if (!p.hasCard(card)) {
            return false;
        }
        if (drawnCard != null && !card.equals(drawnCard)) {
            return false;
        }
        if (!isPlayable(p, card)) {
            return false;
        }

        UnoColor newColor = card.getColor();
//        if (card.isWild()) {
//            if (chosenColor == null) {
//                newColor = bestColorFor(p, card);
//            } else if (chosenColor == UnoColor.WILD) {
//                return false;
//            } else {
//                newColor = chosenColor;
//            }
//        }

        p.removeCard(card);
        unoVulnerable = null;
        drawnCard = null;
        discardPile.push(card);
        topCard = card;
        currentColor = newColor;

        if (p.getHandSize() == 0) {
            finishGame(p);
            return true;
        }
        if (p.getHandSize() == 1) {
            if (!p.hasCalledUno()) {
                unoVulnerable = p;
            }
        } else {
            p.setCalledUno(false);
        }
        applyEffect(card);
        return true;
    }

    public synchronized boolean pickupCard(String username) {
        UnoPlayer p = players.get(username);
        if (!active || p == null || p != currentPlayerInternal() || drawnCard != null) {
            return false;
        }
        unoVulnerable = null;
        UnoCard card = drawFromDeck();
        if (card == null) {
            advance(1);
            return true;
        }
        p.addCard(card);
        p.setCalledUno(false);
        if (isPlayable(p, card)) {
            drawnCard = card;
        } else {
            advance(1);
        }
        return true;
    }

    public synchronized boolean pickupCards(String username, int count) {
        UnoPlayer p = players.get(username);
        if (!active || p == null || count <= 0) {
            return false;
        }
        return giveCards(p, count) > 0;
    }

    public synchronized boolean passTurn(String username) {
        UnoPlayer p = players.get(username);
        if (!active || p == null || p != currentPlayerInternal() || drawnCard == null) {
            return false;
        }
        advance(1);
        return true;
    }

    public synchronized boolean callUno(String username) {
        UnoPlayer p = players.get(username);
        if (!active || p == null) {
            return false;
        }
        boolean lastCard = p.getHandSize() == 1;
        boolean aboutToPlay = p.getHandSize() == 2 && p == currentPlayerInternal() && drawnCard == null;
        if (!lastCard && !aboutToPlay) {
            return false;
        }
        p.setCalledUno(true);
        if (unoVulnerable == p) {
            unoVulnerable = null;
        }
        return true;
    }

    public synchronized boolean catchUno(String username) {
        UnoPlayer catcher = players.get(username);
        if (!active || catcher == null || unoVulnerable == null || unoVulnerable == catcher) {
            return false;
        }
        UnoPlayer target = unoVulnerable;
        unoVulnerable = null;
        giveCards(target, 2);
        return true;
    }

    // ---------------------------------------------------- getters (server)

    public synchronized UnoPlayer getPlayer(String username) {
        return players.get(username);
    }

    @Override
    public synchronized ArrayList<Player> getPlayers() {
        return new ArrayList<Player>(turnList);
    }

    @Override
    public synchronized void setPlayers(ArrayList<Player> newPlayers) {
        if (active) {
            return;
        }
        players.clear();
        turnList.clear();
        for (Player p : newPlayers) {
            if (p instanceof UnoPlayer && !players.containsKey(p.getName())
                    && players.size() < MAX_PLAYERS) {
                players.put(p.getName(), (UnoPlayer) p);
                turnList.add((UnoPlayer) p);
            }
        }
    }

    public synchronized boolean isGameActive() {
        return active;
    }

    public synchronized int getTurnNumber() {
        return turnNumber;
    }

    public synchronized UnoPlayer getWinningPlayer() {
        return winner;
    }

    public synchronized UnoCard getTopCard() {
        return topCard;
    }

    public synchronized UnoColor getCurrentColor() {
        return currentColor;
    }

    public synchronized int getDirection() {
        return direction;
    }

    public synchronized UnoPlayer getCurrentPlayer() {
        return currentPlayerInternal();
    }

    public synchronized UnoPlayer getUnoVulnerable() {
        return unoVulnerable;
    }

    public synchronized int getDeckSize() {
        return deck.size();
    }

    public synchronized List<UnoCard> getDiscardPile() {
        return discardPile.asList();
    }

    public synchronized List<Player> getTurnSequence() {
        List<Player> sequence = new ArrayList<>();
        int n = turnList.size();
        if (!active) {
            sequence.addAll(turnList);
            return sequence;
        }
        for (int i = 0; i < n; i++) {
            sequence.add(turnList.get(Math.floorMod(currentIndex + direction * i, n)));
        }
        return sequence;
    }

    // ----------------------------------------------- abstract Game methods

    @Override
    public synchronized void play() {
        if (!active) {
            startGame();
        }
    }

    @Override
    public synchronized void declareWinner() {
        if (winner != null) {
            System.out.println("Winner: " + winner.getUsername());
        } else {
            System.out.println("The game ended without a winner.");
        }
    }

    // -------------------------------------------------------------- helpers

    private UnoPlayer currentPlayerInternal() {
        return active ? turnList.get(currentIndex) : null;
    }

    private void advance(int steps) {
        int n = turnList.size();
        currentIndex = Math.floorMod(currentIndex + direction * steps, n);
        turnNumber += steps;
        drawnCard = null;
    }

    private UnoPlayer playerAfter(int steps) {
        int n = turnList.size();
        return turnList.get(Math.floorMod(currentIndex + direction * steps, n));
    }

    private void applyEffect(UnoCard card) {
        switch (card.getSymbol()) {
            case SKIP:
                advance(2);
                break;
            case REVERSE:
                direction = -direction;
                advance(turnList.size() == 2 ? 2 : 1);
                break;
            case DRAW_TWO:
                giveCards(playerAfter(1), 2);
                advance(2);
                break;
            case WILD_DRAW_FOUR:
                giveCards(playerAfter(1), 4);
                advance(2);
                break;
            default:
                advance(1);
                break;
        }
    }

    private boolean isPlayable(UnoPlayer p, UnoCard card) {
        if (card.getSymbol() == UnoSymbol.WILD_DRAW_FOUR && strictWildDrawFour) {
            for (UnoCard c : p.getHand()) {
                if (!c.isWild() && c.getColor() == currentColor) {
                    return false;
                }
            }
            return true;
        }
        return card.canPlayOn(topCard, currentColor);
    }

    private UnoColor bestColorFor(UnoPlayer p, UnoCard playing) {
        UnoColor[] colors = UnoColor.standardColors();
        int[] counts = new int[colors.length];
        boolean skippedPlaying = false;
        for (UnoCard c : p.getHand()) {
            if (!skippedPlaying && c.equals(playing)) {
                skippedPlaying = true;
                continue;
            }
            for (int i = 0; i < colors.length; i++) {
                if (c.getColor() == colors[i]) {
                    counts[i]++;
                }
            }
        }
        int best = 0;
        for (int i = 1; i < colors.length; i++) {
            if (counts[i] > counts[best]) {
                best = i;
            }
        }
        return counts[best] == 0 ? colors[random.nextInt(colors.length)] : colors[best];
    }

    private UnoCard drawFromDeck() {
        if (deck.isEmpty()) {
            deck.addAll(discardPile.takeAllButTop());
            deck.shuffle();
        }
        return deck.isEmpty() ? null : deck.draw();
    }

    private int giveCards(UnoPlayer p, int count) {
        int given = 0;
        for (int i = 0; i < count; i++) {
            UnoCard c = drawFromDeck();
            if (c == null) {
                break;
            }
            p.addCard(c);
            given++;
        }
        if (given > 0) {
            p.setCalledUno(false);
        }
        return given;
    }

    private void finishGame(UnoPlayer winningPlayer) {
        winner = winningPlayer;
        active = false;
        unoVulnerable = null;
        drawnCard = null;
        for (UnoPlayer p : turnList) {
            p.setReady(false);
        }
    }
}
