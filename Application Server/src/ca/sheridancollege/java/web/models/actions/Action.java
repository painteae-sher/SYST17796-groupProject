package ca.sheridancollege.java.web.models.actions;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

//an abstract class that functions as a container and methods
//that represent any action a player can perform in the game

@JsonTypeInfo(
	    use = JsonTypeInfo.Id.NAME,
	    include = JsonTypeInfo.As.EXISTING_PROPERTY,
	    property = "actionType",
	    visible = true
	)
	@JsonSubTypes({
	    @JsonSubTypes.Type(value = AttendanceAction.class, name = "ATTENDANCE"),
	    @JsonSubTypes.Type(value = CalloutAction.class, name = "CALLOUT"),
	    @JsonSubTypes.Type(value = DrawAction.class, name = "DRAW"),
	    @JsonSubTypes.Type(value = PlayAction.class, name = "PLAY"),
	    @JsonSubTypes.Type(value = ReadyAction.class, name = "READY"),
	    @JsonSubTypes.Type(value = UnoAction.class, name = "UNO"),
	})
public abstract class Action {
	private ActionType type; //what kind of action this is (used for validation and such)
	private String player;	 //who is performing the action
	
	//execute method to be implemented in all children
	public abstract boolean execute();
	
	
}
