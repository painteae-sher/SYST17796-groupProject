package ca.sheridancollege.java.web.models.actions;

import ca.sheridancollege.java.models.Card;
import ca.sheridancollege.java.models.Player;
import ca.sheridancollege.java.models.UnoColor;
import ca.sheridancollege.java.web.services.RequestValidator;
import ca.sheridancollege.java.web.services.UnoUtil;

import lombok.Getter;

@Getter
public class PlayAction extends Action{ //CalloutAction is a subtype of Action
	private Card card; //the card that was played
	private UnoColor chosenColor; //colour the player picked for a wild card (null for any other card)
	
	public PlayAction(Player player, Card card) {
		this(player, card, null);
	}
	
	public PlayAction(Player player, Card card, UnoColor chosenColor) {
		super(ActionType.PLAY, player); //call super with correct Action Type
		this.card = card; 
		this.chosenColor = chosenColor;
	}
	
	public boolean execute() {
		if(RequestValidator.validate(this)) //ensure the action is allowed before continuing
			//TODO: update this call when uno util updated
			return UnoUtil.playCard(getPlayer(), card, chosenColor); //send action (and chosen colour) to game
		return false;
	}
	


}
