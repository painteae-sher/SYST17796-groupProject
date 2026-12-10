package ca.sheridancollege.java.web.models.actions;

import ca.sheridancollege.java.models.Card;
import ca.sheridancollege.java.models.Player;
import ca.sheridancollege.java.web.services.RequestValidator;
import ca.sheridancollege.java.web.services.UnoUtil;

import lombok.Getter;

@Getter
public class PlayAction extends Action{ //CalloutAction is a subtype of Action
	private Card card; //the card that was played
	
	public PlayAction(Player player, Card card) {
		super(ActionType.PLAY, player); //call super with correct Action Type
		this.card = card; 
	}
	
	public boolean execute() {
		if(RequestValidator.validate(this)) //ensure the action is allowed before continuing
			//TODO: update this call when uno util updated
			return UnoUtil.playCard(); //send action to game
		return false;
	}
	


}
