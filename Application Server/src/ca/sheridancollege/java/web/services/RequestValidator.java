package ca.sheridancollege.java.web.services;

import ca.sheridancollege.java.models.UnoCard;
import ca.sheridancollege.java.models.UnoColor;
import ca.sheridancollege.java.web.models.actions.Action;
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
				UnoUtil.getPlayer(action.getPlayer().getName()) != null
				);
	}
	
	//validate calling uno on another player
	public static boolean validate(CalloutAction action) {
		//TODO: add validation logic
		return false;
	}
	
	//validate card drawing
	public static boolean validate(DrawAction action) {
		if(actionPlayerExists(action)) {
			if(action.getPlayer().getName().equals(UnoUtil.getActivePlayer()))
				return true;
		}
		return false;
	}
	
	//validate playing a card
	public static boolean validate(PlayAction action) {
		//TODO: add card matching logic
		if(actionPlayerExists(action)) {
			if(action.getPlayer().getName().equals(UnoUtil.getActivePlayer())) {
				//a wild card can't be played until the player has chosen
				//one of the four real colours for it
				if(action.getCard() instanceof UnoCard && ((UnoCard) action.getCard()).isWild()) {
					UnoColor chosen = action.getChosenColor();
					return chosen != null && chosen != UnoColor.WILD;
				}
				return true;
			}
		}
		return false;
	}
	
	//validate readying for a game
	public static boolean validate(ReadyAction action) {
		//TODO: add player ready check logic
		if(actionPlayerExists(action)) {
			if(!UnoUtil.isGameActive())
				return true;
		}
		return false;
	}
	
	//validate calling uno
	public static boolean validate(UnoAction action) {
		//TODO: add validation logic
		return false;
	}

}
