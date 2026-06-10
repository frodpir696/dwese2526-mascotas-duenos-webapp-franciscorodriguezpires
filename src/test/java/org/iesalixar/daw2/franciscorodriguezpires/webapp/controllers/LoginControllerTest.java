package org.iesalixar.daw2.franciscorodriguezpires.webapp.controllers;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(
		controllers = LoginController.class,
		properties = {
				"spring.security.oauth2.client.registration.github.client-id=test-client",
				"spring.security.oauth2.client.registration.github.client-secret=test-secret"
		}
)
@AutoConfigureMockMvc(addFilters = false)
class LoginControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	@DisplayName("GET /login debe devolver la vista de login")
	void login_shouldReturnLoginView() throws Exception {
		mockMvc.perform(get("/login"))
				.andExpect(status().isOk())
				.andExpect(view().name("views/login/login"));
	}

	@Test
	@DisplayName("GET /login con errorMessage en sesión lo expone en el modelo")
	void login_shouldExposeSessionErrorMessage() throws Exception {
		MockHttpSession session = new MockHttpSession();
		session.setAttribute("errorMessage", "Usuario no registrado");

		mockMvc.perform(get("/login").session(session))
				.andExpect(status().isOk())
				.andExpect(view().name("views/login/login"))
				.andExpect(model().attribute("errorMessage", "Usuario no registrado"));
	}
}
