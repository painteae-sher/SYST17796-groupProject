package ca.sheridancollege.java.web.models;

import java.util.List;

import ca.sheridancollege.java.models.Card;
import ca.sheridancollege.java.models.Player;
import ca.sheridancollege.java.models.UnoColor;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//this class is to function as a data container for returning JSON
//it does nothing except for this


@Data
@AllArgsConstructor
@NoArgsConstructor
public class GameState {
	private boolean game_active; 	//if the game is in progress or not
	private int turn;				//number of turns since start of game
	private Card top_Card;			//the card on the top of the discard pile (to match)
	private UnoColor current_color;	//the colour to match (the chosen colour if top_Card is a wild)
	private String active_player;	//name of the player currently taking a turn
	private int player_count;		//number of players in game (from 0-4)
	private String winning_player;	//name of the player with the least cards
	private int order;				//the direction of play (either -1 or 1)
	private List<Player> players;	//a list including all players in the game
	
}
