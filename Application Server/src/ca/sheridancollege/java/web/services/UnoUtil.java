package ca.sheridancollege.java.web.services;

import java.util.List;

import ca.sheridancollege.java.game.UnoGame;
import ca.sheridancollege.java.models.Card;
import ca.sheridancollege.java.models.Player;
import ca.sheridancollege.java.models.UnoCard;
import ca.sheridancollege.java.models.UnoColor;
import ca.sheridancollege.java.models.UnoPlayer;

public class UnoUtil {
	private static final UnoGame game = new UnoGame(); //the single game this server runs
	
	//TODO: add parameters
	public static boolean addPlayer() { //add a player to the game
		//TODO: finish method
		return false;
	}
	
	//TODO: add parameters
	public static boolean removePlayer() { //remove a player from the game
		//TODO: finish method
		return false;
	}
	
	//TODO: add parameters
	public static boolean setPlayerReady() { //set player as 'ready' to start game
		//TODO: finish method
		return false;
	}
	
	//place a card on the discard pile; for a wild card chosenColor is the
	//colour the player picked, which becomes the colour to match next
	public static boolean playCard(Player player, Card card, UnoColor chosenColor) {
		if(player == null || !(card instanceof UnoCard))
			return false;
		return game.playCard(player.getName(), (UnoCard) card, chosenColor);
	}
	
	//TODO: add parameters
	public static boolean pickupCard() { //draw a card
		//TODO: finish method
		return false;
	}
	
	//TODO: add parameters
	public static boolean pickupCards() { //draw one or more cards
		//TODO: finish method
		return false;
	}
	
	//TODO: add parameters
	public static boolean callUno() { //call uno for a player
		//TODO: finish method
		return false;
	}
	
	//TODO: add parameters
	public static boolean catchUno() { //a player catches another player not calling uno
		//TODO: finish method
		return false;
	}
	
	public static boolean startGame() { //commence the game
		//TODO: finish method
		return false;
	}
	
	public static boolean endGame() { //end the game
		//TODO: finish method
		return false;
	}
	
	public static Player getPlayer(String username) { //return a player object from its name
		return game.getPlayer(username);
	}
	
	//TODO: add parameters
	public static List<Player> getPlayers(){ //return a list of all players in-game
		//TODO: finish method
		return null;
	}
	
	public static int getPlayerCount() { //return the number of players in-game
		return 0;
	}
	
	public static boolean isGameActive() { //return if the game is in-progress
		return game.isGameActive();
	}
	
	public static int getTurnNumber() { //return number of turns since game start
		//TODO: finish method
		return 0;
	}
	
	public static Card getTopCard() { //return top card of discard pile
		return game.getTopCard();
	}
	
	//return the colour that must be matched next; this is the colour the
	//player chose if the top card is a wild card
	public static UnoColor getCurrentColor() {
		return game.getCurrentColor();
	}
	
	public static String getActivePlayer() { //return player taking a turn
		UnoPlayer active = game.getCurrentPlayer();
		return active == null ? null : active.getName();
	}
	
	public static int getTurnOrder() { //return direction the player list rotates
		//TODO: finish method
		return 0;
	}
	
	public static String getWinningPlayer() { //return name of the player with least cards
		//TODO: finish method
		return null;
	}
}
