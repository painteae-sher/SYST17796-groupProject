package ca.sheridancollege.java.web.models.actions;

import ca.sheridancollege.java.models.Card;
import ca.sheridancollege.java.models.Player;
import ca.sheridancollege.java.web.services.RequestValidator;
import ca.sheridancollege.java.web.services.UnoUtil;


public class UnoAction extends Action{ //CalloutAction is a subtype of Action
	
	//this action has no unique methods or variables
		//this unique class exists to modify the constructor
		//and finish the execute method;
	
	public UnoAction(Player player, Card card) {
		super(ActionType.UNO, player); //call super with correct Action Type
	}
	
	public boolean execute() {
		if(RequestValidator.validate(this)) //ensure the action is allowed before continuing
			//TODO: update this call when uno util updated;
			return UnoUtil.callUno(this.getPlayer().getName()); //send action to game
		return false; 
	}
	


}
