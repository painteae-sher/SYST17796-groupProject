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

import ca.sheridancollege.java.web.services.UnoUtil;


class GameStartTest {

	@Autowired
	MockMvc mvc;
	
	
	@Test
	public void GameStartTestTooFew() { //testing starting a game without enough people
		assertTrue(!UnoUtil.startGame());
	}
	
	@Test
	public void GameStartBoundaryMin() { //testing starting a game with minimum people
		assertTrue(
				UnoUtil.addPlayer("p1") &&
				UnoUtil.setPlayerReady("p1", true) &&
				UnoUtil.addPlayer("p2") &&
				UnoUtil.setPlayerReady("p2", true) &&
				UnoUtil.startGame() &&
				UnoUtil.endGame()
		);
	}
	
	@Test
	public void GameStartGood() { //testing starting a game with three people
		assertTrue(
				UnoUtil.addPlayer("p1") &&
				UnoUtil.setPlayerReady("p1", true) &&
				UnoUtil.addPlayer("p2") &&
				UnoUtil.setPlayerReady("p2", true) &&
				UnoUtil.addPlayer("p3") &&
				UnoUtil.setPlayerReady("p3", true) &&
				UnoUtil.startGame() &&
				UnoUtil.endGame()
		);
	}
	
	@Test
	public void GameStartBoundaryMax() { //testing starting a game with max people
		assertTrue(
				UnoUtil.addPlayer("p1") &&
				UnoUtil.setPlayerReady("p1", true) &&
				UnoUtil.addPlayer("p2") &&
				UnoUtil.setPlayerReady("p2", true) &&
				UnoUtil.addPlayer("p3") &&
				UnoUtil.setPlayerReady("p3", true) &&
				UnoUtil.addPlayer("p4") &&
				UnoUtil.setPlayerReady("p4", true) &&
				UnoUtil.startGame() &&
				UnoUtil.endGame()
		);
	}
	
	@Test
	public void GameStartTooMany() { //testing starting a game with too many people
		assertTrue(!(
				UnoUtil.addPlayer("p1") &&
				UnoUtil.setPlayerReady("p1", true) &&
				UnoUtil.addPlayer("p2") &&
				UnoUtil.setPlayerReady("p2", true) &&
				UnoUtil.addPlayer("p3") &&
				UnoUtil.setPlayerReady("p3", true) &&
				UnoUtil.addPlayer("p4") &&
				UnoUtil.setPlayerReady("p4", true) &&
				UnoUtil.addPlayer("p5") &&
				UnoUtil.setPlayerReady("p5", true) &&
				UnoUtil.startGame() &&
				UnoUtil.endGame()
		));
	}
	
	@Test
	public void GameStartUnready() { //testing starting when no player is ready
		assertTrue(!(
				UnoUtil.addPlayer("p1") &&
				UnoUtil.addPlayer("p2") &&
				UnoUtil.addPlayer("p3") &&
				UnoUtil.startGame() &&
				UnoUtil.endGame()
		));
	}

}
