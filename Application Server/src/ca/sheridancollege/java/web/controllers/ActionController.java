package ca.sheridancollege.java.web.controllers;

import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import ca.sheridancollege.java.web.models.actions.PlayAction;

@RestController
public class ActionController {

	@PutMapping("/play") //collect action from the /play url
	@ResponseBody()
	//collect the Play Action from the request
	public boolean getPlayer(@RequestBody PlayAction action) {
		return action.execute(); //automatically validate and execute the action
	}
}
