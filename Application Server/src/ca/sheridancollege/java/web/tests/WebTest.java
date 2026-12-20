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
	void testWebFetch() throws Exception{
		try {
			System.out.println("trying");
			String name = "azzie";
			ResultActions ra = mvc.perform(MockMvcRequestBuilders.get("/state")
				.accept(MediaType.APPLICATION_JSON))
				.andDo(print())
				.andExpect(status().isOk());
			//above code throws error if it does not work
			assertTrue(true);
		}
		catch(Exception e) {
			assertTrue(false);
		}
	}
	
	@Test
	void testWebJoin() throws Exception {
	    try {
	        System.out.println("trying");
	        String payload = """
	                {"actionType": "ATTENDANCE", "player": "p1", "present": true}
	                """;

	        ResultActions ra = mvc.perform(MockMvcRequestBuilders.post("/")
	                .contentType(MediaType.APPLICATION_JSON)
	                .content(payload)
	                .accept(MediaType.APPLICATION_JSON))
	                .andDo(print())
	                .andExpect(status().isOk());
	        //above code will throw error if not successful
	        assertTrue(true);
	    } catch (Exception e) {
	        assertTrue(false);
	    }
	}
	
	@Test
	void testWebJoinWrongType() throws Exception {
	    try {
	        System.out.println("trying");
	        String payload = """
	                {"actionType": "PLAY", "player": "p1", "present": true}
	                """;

	        ResultActions ra = mvc.perform(MockMvcRequestBuilders.post("/")
	                .contentType(MediaType.APPLICATION_JSON)
	                .content(payload)
	                .accept(MediaType.APPLICATION_JSON))
	                .andDo(print())
	                .andExpect(status().isOk());
	        //above code will throw error if not successful
	        //it is designed to throw an error
	        assertTrue(false);
	    } catch (Exception e) {
	        assertTrue(true);
	    }
	}

}
