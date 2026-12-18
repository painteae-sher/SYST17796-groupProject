package ca.sheridancollege.java.web.models.actions;

import ca.sheridancollege.java.models.Card;
import ca.sheridancollege.java.models.Player;
import ca.sheridancollege.java.web.services.RequestValidator;
import ca.sheridancollege.java.web.services.UnoUtil;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CalloutAction extends Action{ //CalloutAction is a subtype of Action
	
	//this action has no unique methods or variables
	//this unique class exists to modify the constructor
	//and finish the execute method;
	
	public CalloutAction(String player, Card card) {
		super(ActionType.CALLOUT, player); //call super with correct Action Type
	}
	
	public boolean execute() {
		if(RequestValidator.validate(this)) //ensure the action is allowed before continuing
			//TODO: update this call when uno util updated
			return UnoUtil.catchUno(this.getPlayer()); //send action to game
		return false;
	}


}
