package ca.sheridancollege.java.web.controllers;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import ca.sheridancollege.java.web.models.actions.Action;
import ca.sheridancollege.java.web.models.actions.AttendanceAction;
import ca.sheridancollege.java.web.models.actions.CalloutAction;
import ca.sheridancollege.java.web.models.actions.DrawAction;
import ca.sheridancollege.java.web.models.actions.PlayAction;
import ca.sheridancollege.java.web.models.actions.ReadyAction;
import ca.sheridancollege.java.web.models.actions.UnoAction;

@RestController
public class ActionController {

	@PostMapping("/") //collect action from the /play url
	@ResponseBody()
	//collect the Play Action from the request
	public boolean attendance(@RequestBody Action action) {
		return switch (action) {
		case AttendanceAction attendance -> attendance.execute();
		case CalloutAction callout -> callout.execute();
		case DrawAction draw -> draw.execute();
		case PlayAction play -> play.execute();
		case ReadyAction ready -> ready.execute();
		case UnoAction uno -> uno.execute();
		default -> false;
		};
	}
}
