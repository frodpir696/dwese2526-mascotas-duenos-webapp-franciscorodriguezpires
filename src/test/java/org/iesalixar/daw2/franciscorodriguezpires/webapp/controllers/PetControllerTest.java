package org.iesalixar.daw2.franciscorodriguezpires.webapp.controllers;

import org.iesalixar.daw2.franciscorodriguezpires.webapp.dao.OwnerDAO;
import org.iesalixar.daw2.franciscorodriguezpires.webapp.dao.PetDAO;
import org.iesalixar.daw2.franciscorodriguezpires.webapp.entities.Owner;
import org.iesalixar.daw2.franciscorodriguezpires.webapp.entities.Pet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(
		controllers = PetController.class,
		properties = {
				"spring.security.oauth2.client.registration.github.client-id=test-client",
				"spring.security.oauth2.client.registration.github.client-secret=test-secret"
		}
)
@AutoConfigureMockMvc(addFilters = false)
class PetControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private PetDAO petDAO;

	@MockBean
	private OwnerDAO ownerDAO;

	@MockBean
	private MessageSource messageSource;

	@Test
	@DisplayName("GET /pets debe devolver la vista de listado con mascotas")
	void listPets_shouldReturnListView() throws Exception {
		Owner owner = createOwner(1L, "12345678A", "Juan Pérez", "juan@example.com", "600123123", "Calle Mayor 1");
		Pet pet = new Pet(10L, "MC-001", "Luna", "Perro", "Labrador", LocalDate.of(2020, 5, 20), owner);
		Page<Pet> page = new PageImpl<>(List.of(pet), PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "name")), 1);

		given(petDAO.findAll(any())).willReturn(page);

		mockMvc.perform(get("/pets"))
				.andExpect(status().isOk())
				.andExpect(view().name("views/pet/pet-list"))
				.andExpect(model().attributeExists("page"))
				.andExpect(model().attribute("sortParam", "name,asc"));
	}

	@Test
	@DisplayName("GET /pets/detail?id=1 debe devolver la vista de detalle")
	void showDetail_shouldReturnDetailView() throws Exception {
		Owner owner = createOwner(2L, "87654321B", "Ana López", "ana@example.com", "699888777", "Avenida del Sol 10");
		Pet pet = new Pet(11L, "MC-002", "Milo", "Gato", "Europeo", LocalDate.of(2021, 1, 15), owner);

		given(petDAO.findById(11L)).willReturn(Optional.of(pet));

		mockMvc.perform(get("/pets/detail").param("id", "11"))
				.andExpect(status().isOk())
				.andExpect(view().name("views/pet/pet-detail"))
				.andExpect(model().attributeExists("pet"));
	}

	@Test
	@DisplayName("POST /pets/delete cuando no existe debe redirigir con flash error")
	void deletePet_whenNotFound_shouldRedirectWithFlashMessage() throws Exception {
		given(petDAO.findById(99L)).willReturn(Optional.empty());
		given(messageSource.getMessage(eq("msg.pet-controller.detail.notFound"), isNull(), any(Locale.class)))
				.willReturn("Mascota no encontrada");

		mockMvc.perform(post("/pets/delete").param("id", "99"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/pets"))
				.andExpect(flash().attribute("errorMessage", "Mascota no encontrada"));
	}

	private static Owner createOwner(Long id, String documentNumber, String fullName, String email, String phoneNumber, String address) {
		Owner owner = new Owner(documentNumber, fullName, email, phoneNumber, address);
		owner.setId(id);
		return owner;
	}
}
