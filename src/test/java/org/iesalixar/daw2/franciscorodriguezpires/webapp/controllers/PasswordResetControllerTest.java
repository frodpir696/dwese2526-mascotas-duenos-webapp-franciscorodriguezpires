package org.iesalixar.daw2.franciscorodriguezpires.webapp.controllers;

import org.iesalixar.daw2.franciscorodriguezpires.webapp.services.PasswordResetService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.MessageSource;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = PasswordResetController.class)
@AutoConfigureMockMvc(addFilters = false)
class PasswordResetControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private PasswordResetService passwordResetService;

	@MockBean
	private MessageSource messageSource;

	@Test
	@DisplayName("GET /login/forgot-password debe mostrar el formulario")
	void showForgotPasswordForm_shouldReturnView() throws Exception {
		mockMvc.perform(get("/login/forgot-password"))
				.andExpect(status().isOk())
				.andExpect(view().name("views/reset-password/forgot-password"))
				.andExpect(model().attributeExists("dto"));
	}

	@Test
	@DisplayName("POST /login/forgot debe redirigir con mensaje de éxito")
	void handleForgotPassword_shouldRedirectWithSuccessMessage() throws Exception {
		when(passwordResetService.requestPasswordReset(eq("admin"), any(), any()))
				.thenReturn("http://localhost/login/reset-password?token=abc123");
		when(messageSource.getMessage(eq("msg.password-reset.request.sent"), any(), any()))
				.thenReturn("Si existe una cuenta asociada, se ha enviado un enlace para restablecer la contraseña.");

		mockMvc.perform(post("/login/forgot")
						.param("username", "admin"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/login/forgot-password"))
				.andExpect(flash().attributeExists("successMessage"));
	}

	@Test
	@DisplayName("GET /login/reset-password debe precargar el token en el modelo")
	void showResetPasswordForm_shouldReturnViewWithToken() throws Exception {
		mockMvc.perform(get("/login/reset-password").param("token", "abc123"))
				.andExpect(status().isOk())
				.andExpect(view().name("views/reset-password/reset-password"))
				.andExpect(model().attributeExists("dto"));
	}
}
