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


class DefaultServiceTest {

	@Autowired
	MockMvc mvc;
	
	
	//TESTING BEFORE ANY GAME LOGIC
	@Test
	void activePlayerTest(){
		
		assertTrue(UnoUtil.getActivePlayer()==null);
	}
	
	@Test
	void playerGetTest() {
		assertTrue(UnoUtil.getPlayer("azzie")==null);
	}
	
	@Test
	void playerCountZeroTest() {
		assertTrue(UnoUtil.getPlayerCount() == 0);
	}
	
	@Test
	void emptyPlayerListTest() {
		assertTrue(UnoUtil.getPlayers().size() == 0);
	}
	
	@Test
	void NoTopCardTest() {
		assertTrue(UnoUtil.getTopCard() == null);
	}
	
	@Test
	void TurnNumberZeroTest() {
		assertTrue(UnoUtil.getTurnNumber() == 0);
	}
	
	@Test
	void DefaultTurnOrderTest() {
		assertTrue(UnoUtil.getTurnOrder() == 1);
	}
	
	@Test
	void NoWinningPlayerTest() {
		assertTrue(UnoUtil.getWinningPlayer() == null);
	}

}
