package ca.sheridancollege.java.web.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class HelpController {

	
	@GetMapping("/")
	@ResponseBody
	public String apiHelp() {
		String toReturn =
		"<h1>WEB API HELP</h1>"+
		"<h2>VIEWING A PLAYER</h2>"+
		"<p>GET: localhost:8080/player/{username}</p>"+
		"<h2>VIEWING GAME STATE</h2>"+
		"<p>GET: localhost:8080/state</p>"+
		"<h2>STARTING THE GAME</h2>"+
		"<p>POST: localhost:8080/start</h2>"+
		"<h2>PERFORMING AN ACTION</h2>"+
		"<p>POST: localhost:8080/</p>"+
		"<p>INFO: this is used for all actions, changing the JSON included in the body changes the action performed as shown below</p>"+
		
		"<h3>PLAYER JOIN/LEAVE BODY</h3>"+
		"<p>{\r\n"
		+ "    \"actionType\": \"ATTENDANCE\",\r\n"
		+ "    \"player\": \"username\",\r\n"
		+ "    \"present\": booleanValue\r\n"
		+ "}</p>"+
		
		"<h3>PLAYER READY/UNREADY BODY</h3>"+
		"<p>{\r\n"
		+ "    \"actionType\": \"READY\",\r\n"
		+ "    \"player\": \"username\",\r\n"
		+ "    \"ready\": booleanValue\r\n"
		+ "}</p>"+
		
		"<h3>PLAY CARD BODY</h3>"+
		"<p>{\r\n"
		+ "    \"actionType\": \"PLAY\",\r\n"
		+ "    \"player\": \"username\",\r\n"
		+ "    \"card\":                {\r\n"
		+ "                    \"color\": \"cardColor\",\r\n"
		+ "                    \"symbol\": \"cardSymbol\",\r\n"
		+ "                    \"wild\": booleanValue\r\n"
		+ "                }\r\n"
		+ "}</p>"+
		
		"<h3>DRAW CARD BODY</h3>"+
		"<p>{\r\n"
		+ "    \"actionType\": \"DRAW\",\r\n"
		+ "    \"player\": \"username\"\r\n"
		+ "}</p>"+
		
		"<h3>UNO BODY</h3>"+
		"<p>{\r\n"
		+ "    \"actionType\": \"UNO\",\r\n"
		+ "    \"player\": \"username\"\r\n"
		+ "}</p>"+
		
		"<h3>UNO CALLOUT BODY</h3>"+
		"<p>{\r\n"
		+ "    \"actionType\": \"CALLOUT\",\r\n"
		+ "    \"player\": \"username\"\r\n"
		+ "}</p>"
		;
		return toReturn;
		
	}
	
}
