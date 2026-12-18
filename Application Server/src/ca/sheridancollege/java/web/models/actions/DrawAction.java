package ca.sheridancollege.java.web.models.actions;

import ca.sheridancollege.java.models.Player;
import ca.sheridancollege.java.web.services.RequestValidator;
import ca.sheridancollege.java.web.services.UnoUtil;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DrawAction extends Action{ //CalloutAction is a subtype of Action
	private int drawAmount; //number of cards to draw
	
	public DrawAction(String player, int drawAmount) {
		super(ActionType.DRAW, player); //call super with correct Action Type
		this.drawAmount = drawAmount;
	}
	
	public boolean execute() {
		if(RequestValidator.validate(this)) //ensure the action is allowed before continuing
			//TODO: update this draw to include card count when uno util updated
			return UnoUtil.pickupCards(this.getPlayer(), drawAmount); //send action to game
		return false;
	}
	


}
