package ca.sheridancollege.java.web.services;

import ca.sheridancollege.java.models.UnoColor;
import ca.sheridancollege.java.web.models.actions.Action;
import ca.sheridancollege.java.web.models.actions.AttendanceAction;
import ca.sheridancollege.java.web.models.actions.CalloutAction;
import ca.sheridancollege.java.web.models.actions.DrawAction;
import ca.sheridancollege.java.web.models.actions.PlayAction;
import ca.sheridancollege.java.web.models.actions.ReadyAction;
import ca.sheridancollege.java.web.models.actions.UnoAction;


//this is a fairly large class
//it handles validation of any incoming requests
//this ensures that any incoming actions are allowed before playing them
public class RequestValidator {
	
	
	//helper method used to check if the action's player is valid, and that the player exists
	private static boolean actionPlayerExists(Action action) {
		return (
				action.getPlayer() != null &&
				UnoUtil.getPlayer(action.getPlayer()) != null
				);
	}
	
	//validate calling uno on another player
	public static boolean validate(CalloutAction action) {
		//TODO: add validation logic
		return actionPlayerExists(action);
	}
	
	//validate card drawing
	public static boolean validate(DrawAction action) {
		if(actionPlayerExists(action)) {
			if(action.getPlayer().equals(UnoUtil.getActivePlayer()))
				return true;
		}
		return false;
	}
	
	//validate playing a card
	public static boolean validate(PlayAction action) {
		//TODO: add card matching logic
		if (
			action.getCard().getColor() != null && action.getCard().getClass() != null &&
			actionPlayerExists(action) &&
			action.getPlayer().equals(UnoUtil.getActivePlayer()) &&
			UnoUtil.hasCard(action.getPlayer(), action.getCard())) {
			System.out.println("player has card");
			if((
					UnoUtil.getTopCard().getSymbol() == action.getCard().getSymbol() || 
					UnoUtil.getTopCard().getColor() == action.getCard().getColor() ||
					action.getCard().getSymbol().isWild()
					) && action.getCard().getColor() != UnoColor.WILD
		){return true;}
		}
		return false;
	}
	
	//validate readying for a game
	public static boolean validate(ReadyAction action) {
		//TODO: add player ready check logic
		if(actionPlayerExists(action)) {
			if(!UnoUtil.isGameActive()) {
				
				return true;
			}
		}
		return false;
	}
	
	//validate calling uno
	public static boolean validate(UnoAction action) {
		//TODO: add validation logic
		if(actionPlayerExists(action) && action.getPlayer().equals(UnoUtil.getActivePlayer()) &&
				UnoUtil.getPlayer(action.getPlayer()).getHandSize() == 1) return true;
		return false;
	}
	
	public static boolean validate(AttendanceAction action) {
		return(
				actionPlayerExists(action) != action.isPresent()
		);
	}

}
