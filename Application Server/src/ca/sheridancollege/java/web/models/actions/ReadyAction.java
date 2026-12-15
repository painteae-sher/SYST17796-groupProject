package ca.sheridancollege.java.web.models.actions;

import ca.sheridancollege.java.models.Player;
import ca.sheridancollege.java.web.services.RequestValidator;
import ca.sheridancollege.java.web.services.UnoUtil;

import lombok.Getter;

@Getter
public class ReadyAction extends Action{ //CalloutAction is a subtype of Action
	private boolean ready; //if the player is ready to start the game
	
	public ReadyAction(Player player, boolean ready) {
		super(ActionType.PLAY, player); //call super with correct Action Type
		this.ready = ready;
	}
	
	public boolean execute() {
		if(RequestValidator.validate(this)) //ensure the action is allowed before continuing
			//TODO: update this call when uno util updated
			return UnoUtil.setPlayerReady(this.getPlayer().getName(), ready); //send action to game
		return false;
	}
	


}
