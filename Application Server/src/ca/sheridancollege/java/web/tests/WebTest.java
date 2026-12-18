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

@SpringBootTest
@AutoConfigureMockMvc
class WebTest {

	@Autowired
	MockMvc mvc;
	
	@Test
	void viewPlayer() throws Exception{
		try {
			System.out.println("trying");
			String name = "azzie";
			ResultActions ra = mvc.perform(MockMvcRequestBuilders.get("/state")
				.accept(MediaType.APPLICATION_JSON))
				.andDo(print())
				.andExpect(status().isOk());
			System.out.println("got");
			String result = ra.andReturn().getResponse().getContentAsString();
			System.out.println(result);
			assertTrue(true);
		}
		catch(Exception e) {
			System.out.println(e);
			assertTrue(false);
		}
	}

}
