package ca.sheridancollege.java.web.models.actions;

import ca.sheridancollege.java.models.Player;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor

//an abstract class that functions as a container and methods
//that represent any action a player can perform in the game
public abstract class Action {
	private ActionType type; //what kind of action this is (used for validation and such)
	private Player player;	 //who is performing the action
	
	//execute method to be implemented in all children
	public abstract boolean execute();
	
	
}
