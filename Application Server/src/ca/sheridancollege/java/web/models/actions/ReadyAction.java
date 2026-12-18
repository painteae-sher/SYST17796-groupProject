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
public class ReadyAction extends Action{ //CalloutAction is a subtype of Action
	private boolean ready; //if the player is ready to start the game
	
	public ReadyAction(String player, boolean ready) {
		super(ActionType.PLAY, player); //call super with correct Action Type
		this.ready = ready;
	}
	
	public boolean execute() {
		System.out.println("executing...");
		if(RequestValidator.validate(this)) {//ensure the action is allowed before continuing
			System.out.println("ready valid");
			//TODO: update this call when uno util updated
			return UnoUtil.setPlayerReady(this.getPlayer(), ready); 
		}//send action to game
		return false;
	}
	


}
