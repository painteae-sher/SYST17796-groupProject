package ca.sheridancollege.java.web.services;

import java.util.List;

import ca.sheridancollege.java.game.UnoGame;
import ca.sheridancollege.java.models.Player;
import ca.sheridancollege.java.models.UnoCard;
import ca.sheridancollege.java.models.UnoColor;
import ca.sheridancollege.java.models.UnoPlayer;

public class UnoUtil {
    
    static UnoGame game = new UnoGame();
	//TODO: add parameters
	public static boolean addPlayer(String username) { //add a player to the game
		//TODO: finish method
                return game.addPlayer(username);
	}
	
	//TODO: add parameters
	public static boolean removePlayer(String username) { //remove a player from the game
		//TODO: finish method
                return game.removePlayer(username);
	}
	
	//TODO: add parameters
	public static boolean setPlayerReady(String username, boolean isReady) { //set player as 'ready' to start game
		//TODO: finish method
                return game.setPlayerReady(username, isReady);
	}
	
	//TODO: add parameters
	public static boolean playCard(String username, UnoCard card) { //place a card on the discard
		//TODO: finish method
                return game.playCard(username, card);
	}
	
	//TODO: add parameters
	public static boolean pickupCard(String username) { //draw a card
		//TODO: finish method
                return (game.pickupCard(username) && game.passTurn(username));
	}
	
	//TODO: add parameters
	public static boolean pickupCards(String username, int count) { //draw one or more cards
		//TODO: finish method
		return game.pickupCards(username, count);
	}
	
	//TODO: add parameters
	public static boolean callUno(String username) { //call uno for a player
		//TODO: finish method
		return game.callUno(username);
	}
	
	//TODO: add parameters
	public static boolean catchUno(String username) { //a player catches another player not calling uno
		//TODO: finish method
		return game.catchUno(username);
	}
	
	public static boolean startGame() { //commence the game
		//TODO: finish method
		return game.startGame();
	}
	
	public static boolean endGame() { //end the game
		//TODO: finish method
		return game.endGame();
	}
	
	//TODO: add parameters
	public static UnoPlayer getPlayer(String username) { //return a player object from its name
		//TODO: finish method
		UnoPlayer toReturn = game.getPlayer(username);
		return toReturn;
	}
	
	//TODO: add parameters
	public static List<Player> getPlayers(){ //return a list of all players in-game
		//TODO: finish method
		return game.getPlayers();
	}
	
	public static int getPlayerCount() { //return the number of players in-game
		return game.getPlayers().size();
	}
	
	public static boolean isGameActive() { //return if the game is in-progress
		//TODO: finish method
		return game.isGameActive();
	}
	
	public static int getTurnNumber() { //return number of turns since game start
		//TODO: finish method
		return game.getTurnNumber();
	}
	
	public static UnoCard getTopCard() { //return top card of discard pile
		//TODO: finish method
		return game.getTopCard();
	}
	
	public static String getActivePlayer() { //return player taking a turn
		//TODO: finish method
		Player player = game.getCurrentPlayer();
		if(player != null) {
			return player.getName();
		}
		else return null;
		
	}
	
	public static int getTurnOrder() { //return direction the player list rotates
		//TODO: finish method
		return game.getDirection();
	}
	
	public static String getWinningPlayer() { //return name of the player with least cards
		//TODO: finish method
		Player player = game.getWinningPlayer();
		if(player != null) {
			return player.getName();
		}
		else return null;
	}
	
	public static boolean hasCard(String player, UnoCard card) {
		return UnoUtil.getPlayer(player).hasCard(card);
	}
	
	public static UnoColor getCurrentColor() {
		return game.getCurrentColor();
	}
}
