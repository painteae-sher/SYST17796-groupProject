package ca.sheridancollege.java.web.models.actions;


//stores all potential actions a player can perform
public enum ActionType {
	READY,		//if a player is 'ready' to start the game
	DRAW,		//if a player draws one or more cards (one for now) 
	PLAY,		//if a player plays a card in-game
	UNO,		//if a player calls UNO
	CALLOUT,		//if a player catches another NOT calling UNO
	ATTENDANCE
}
