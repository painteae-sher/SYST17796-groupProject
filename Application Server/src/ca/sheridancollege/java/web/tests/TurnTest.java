package ca.sheridancollege.java.web.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import ca.sheridancollege.java.models.UnoCard;
import ca.sheridancollege.java.models.UnoColor;
import ca.sheridancollege.java.models.UnoPlayer;
import ca.sheridancollege.java.models.UnoSymbol;
import ca.sheridancollege.java.web.models.actions.PlayAction;
import ca.sheridancollege.java.web.services.UnoUtil;


class TurnTest {

	@Autowired
	MockMvc mvc;
	
	
	//TESTING BEFORE ANY GAME LOGIC

	
	@Test
	void playCardTest() { //test if turn functions work by starting a game and playing a card if any exist
		boolean startedGame = ( //if a card cannot be played, a card should instead be drawn
		UnoUtil.addPlayer("p1")&&
		UnoUtil.addPlayer("p2")&&
		UnoUtil.setPlayerReady("p1", true) &&
		UnoUtil.setPlayerReady("p2", true) &&
		UnoUtil.startGame() &&
		UnoUtil.isGameActive()
		);
		boolean playedTurn = false;
		boolean advancedTurn = false;
		if(startedGame) {
			UnoPlayer player = UnoUtil.getPlayer(UnoUtil.getActivePlayer());
			for(UnoCard c : player.getHand()) {
				if(!c.getSymbol().isWild() && !c.getSymbol().isAction()) {
					PlayAction action = new PlayAction(player.getName(), c);
					playedTurn = action.execute();
					if(playedTurn) break;
				}
				
			}
			
			advancedTurn = playedTurn?
					!player.getUsername().equals(UnoUtil.getActivePlayer()):
						UnoUtil.pickupCard(player.getUsername()) && !player.getUsername().equals(UnoUtil.getActivePlayer());
		}
		assertTrue(startedGame && playedTurn && advancedTurn);
	}
	
	@Test
	void playInvalidCard() { //what happens if an invalid card is played?
		boolean startedGame = ( //if a card cannot be played, a card should instead be drawn
				UnoUtil.addPlayer("p1")&&
				UnoUtil.addPlayer("p2")&&
				UnoUtil.setPlayerReady("p1", true) &&
				UnoUtil.setPlayerReady("p2", true) &&
				UnoUtil.startGame() &&
				UnoUtil.isGameActive()
				);
				boolean playedTurn = false;
				boolean advancedTurn = false;
				if(startedGame) {
					UnoPlayer player = UnoUtil.getPlayer(UnoUtil.getActivePlayer());
					
					UnoCard toPlay = new UnoCard(UnoColor.RED, UnoSymbol.THREE); //play a red three
					if(player.hasCard(toPlay)) player.removeCard(toPlay); //if player has a red three, remove it before playing

					PlayAction action = new PlayAction(player.getName(), toPlay);
					playedTurn = action.execute();
					
					assertTrue(startedGame && !playedTurn && !advancedTurn);
				}
	}
	

}
