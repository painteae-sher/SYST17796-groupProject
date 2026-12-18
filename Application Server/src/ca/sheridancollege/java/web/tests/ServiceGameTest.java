package ca.sheridancollege.java.web.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import ca.sheridancollege.java.models.Player;
import ca.sheridancollege.java.web.services.UnoUtil;


class ServiceGameTest {

	@Autowired
	MockMvc mvc;
	
	
	//TESTING BEFORE ANY GAME LOGIC

	
	@Test
	void joinTest() {
		boolean passed = (
		UnoUtil.addPlayer("Azzie")&&
		UnoUtil.addPlayer("Mac")&&
		UnoUtil.addPlayer("Kei")&&
		UnoUtil.getPlayers().size() == 3 &&
		UnoUtil.getPlayer("Azzie") != null &&
		UnoUtil.setPlayerReady("Azzie", true) &&
		UnoUtil.setPlayerReady("Mac", true) &&
		UnoUtil.setPlayerReady("Kei", true) &&
		UnoUtil.startGame() &&
		UnoUtil.isGameActive()
		);
		System.out.println(UnoUtil.getTopCard().toString());
		assertTrue(passed);
	}

}
