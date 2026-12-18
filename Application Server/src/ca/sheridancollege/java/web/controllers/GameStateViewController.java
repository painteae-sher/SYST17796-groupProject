package ca.sheridancollege.java.web.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import ca.sheridancollege.java.models.Player;
import ca.sheridancollege.java.web.models.GameState;
import ca.sheridancollege.java.web.services.UnoUtil;
import org.springframework.web.bind.annotation.PostMapping;

@RestController
public class GameStateViewController {

	@GetMapping("/state") //respond to GET requests at /state
	@ResponseBody
	public GameState getPlayer() { //expecting a GameState object return
		System.out.println("getting state");
		//create and return a GameState
		return new GameState(
				UnoUtil.isGameActive(),		//go through all constructor needs
				UnoUtil.getTurnNumber(),	//and return the applicable values
				UnoUtil.getTopCard(),		//from UnoUtil
				UnoUtil.getActivePlayer(),
				UnoUtil.getPlayerCount(),
				UnoUtil.getWinningPlayer(),
				UnoUtil.getTurnOrder(),
				UnoUtil.getPlayers()
				);
	}
        
        @PostMapping("/start")
        @ResponseBody
        public boolean startGame(){
            return UnoUtil.startGame();
        }
}
