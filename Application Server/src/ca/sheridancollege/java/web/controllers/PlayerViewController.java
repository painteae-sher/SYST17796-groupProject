package ca.sheridancollege.java.web.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import ca.sheridancollege.java.models.Player;
import ca.sheridancollege.java.web.services.UnoUtil;

@RestController
public class PlayerViewController {

	@GetMapping("/player/{name}") //respond to GET requests at /player/
	@ResponseBody()				  //the name of the player to fetch is
								  //included in the URL
	public Player getPlayer(@PathVariable String name) {
		//TODO: add validation or return some kind of error if the
		//player does not exist
		
		//use UnoUtil to retrieve the player
		System.out.println("looking for "+name);
		return UnoUtil.getPlayer(name);
	}
}
