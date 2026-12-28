package ro.zizicu.nwbase;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import ro.zizicu.nwbase.TestApp.*;

/** Runs the base classes in a small application, the way the services use them. */
@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@AutoConfigureMockMvc
class CrudApiTest {

	@Autowired MockMvc mvc;
	@Autowired ItemRepository items;
	@Autowired ChildRepository children;
	Integer id;

	@BeforeEach
	void setUp() {
		children.deleteAll();
		items.deleteAll();
		Item item = new Item();
		item.setName("first");
		id = items.save(item).getId();
	}

	@Test
	void createWithoutIdInserts() throws Exception {
		post("{\"name\":\"second\"}").andExpect(status().isCreated()).andExpect(jsonPath("$.name").value("second"));
	}

	@Test
	void createWithExistingIdIsRefusedAndChangesNothing() throws Exception {
		post("{\"id\":" + id + ",\"name\":\"overwritten\"}")
				.andExpect(status().isConflict()).andExpect(jsonPath("$.status").value(409));
		mvc.perform(get("/items/" + id)).andExpect(jsonPath("$.name").value("first"));
	}

	@Test
	void createWithInvalidBodyIsRefused() throws Exception {
		post("{\"name\":\"\"}").andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.startsWith("name: ")));
	}

	@Test
	void deleteRemovesTheRow() throws Exception {
		mvc.perform(delete("/items/" + id)).andExpect(status().isNoContent());
		mvc.perform(get("/items/" + id)).andExpect(status().isNotFound());
	}

	@Test
	void deleteOfMissingRowIsNotFound() throws Exception {
		mvc.perform(delete("/items/999999")).andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void deleteOfRowInUseIsConflict() throws Exception {
		Child child = new Child();
		child.setItem(items.findById(id).orElseThrow());
		children.save(child);
		mvc.perform(delete("/items/" + id)).andExpect(status().isConflict());
	}

	private org.springframework.test.web.servlet.ResultActions post(String json) throws Exception {
		return mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/items")
				.contentType(MediaType.APPLICATION_JSON).content(json));
	}
}
