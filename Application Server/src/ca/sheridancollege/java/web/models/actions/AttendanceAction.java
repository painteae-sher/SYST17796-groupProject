package ca.sheridancollege.java.web.models.actions;

import ca.sheridancollege.java.web.services.RequestValidator;
import ca.sheridancollege.java.web.services.UnoUtil;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AttendanceAction extends Action{ //CalloutAction is a subtype of Action
	private boolean present;
	
	public boolean isPresent() {return present;}
	
	public AttendanceAction(String player, boolean present) {
		super(ActionType.ATTENDANCE, player); //call super with correct Action Type
		this.present = present; 
	}
	public AttendanceAction(ActionType type, String player, boolean present) {
		this(player, present);
	}
	
	public boolean execute() {
		if(RequestValidator.validate(this)) //ensure the action is allowed before continuing
			//TODO: update this call when uno util updated
			return present?
				UnoUtil.addPlayer(this.getPlayer()):
				UnoUtil.removePlayer(this.getPlayer()); //send action to game
		return false;
	}
	


}
