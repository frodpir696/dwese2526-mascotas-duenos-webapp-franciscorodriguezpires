package org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dao.OwnerDAO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dao.PetDAO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dtos.OwnerDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dtos.PetCreateDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dtos.PetDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dtos.PetDetailDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dtos.PetUpdateDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.entities.Owner;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.entities.Pet;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.mappers.OwnerMapper;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.mappers.PetMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Controller
@RequestMapping("/pets")
@RequiredArgsConstructor
public class PetController {

	private static final Logger logger = LoggerFactory.getLogger(PetController.class);

	private final PetDAO petDAO;
	private final OwnerDAO ownerDAO;
	private final MessageSource messageSource;

	@GetMapping
	public String listPets(@PageableDefault(size = 10, sort = "name", direction = Sort.Direction.ASC) Pageable pageable,
						   Model model,
						   Locale locale) {
		try {
			Page<PetDTO> page = petDAO.findAll(pageable).map(PetMapper::toDTO);
			model.addAttribute("page", page);

			String sortParam = "name,asc";
			if (page.getSort().isSorted()) {
				Sort.Order order = page.getSort().iterator().next();
				sortParam = order.getProperty() + "," + order.getDirection().name().toLowerCase();
			}
			model.addAttribute("sortParam", sortParam);
		} catch (Exception e) {
			logger.error("Error al listar las mascotas: {}", e.getMessage(), e);
			model.addAttribute("page", Page.empty(pageable));
			model.addAttribute("sortParam", "name,asc");
			model.addAttribute("errorMessage", messageSource.getMessage("msg.pet-controller.list.error", null, locale));
		}
		return "views/pet/pet-list";
	}

	@GetMapping("/new")
	public String showNewForm(Model model) {
		model.addAttribute("pet", new PetCreateDTO());
		model.addAttribute("editMode", false);
		model.addAttribute("listOwners", ownerDAO.findAllByOrderByFullNameAsc().stream().map(OwnerMapper::toDTO).toList());
		return "views/pet/pet-form";
	}

	@PostMapping("/insert")
	public String insertPet(@Valid @ModelAttribute("pet") PetCreateDTO petDTO,
							BindingResult result,
							Model model,
							Locale locale) {
		if (result.hasErrors()) {
			model.addAttribute("editMode", false);
			model.addAttribute("listOwners", ownerDAO.findAllByOrderByFullNameAsc().stream().map(OwnerMapper::toDTO).toList());
			return "views/pet/pet-form";
		}
		try {
			if (petDAO.existsByMicrochipCode(petDTO.getMicrochipCode())) {
				model.addAttribute("errorMessage", messageSource.getMessage("msg.pet-controller.insert.microchipExist", null, locale));
				model.addAttribute("editMode", false);
				model.addAttribute("listOwners", ownerDAO.findAllByOrderByFullNameAsc().stream().map(OwnerMapper::toDTO).toList());
				return "views/pet/pet-form";
			}
			Optional<Owner> ownerOpt = ownerDAO.findById(petDTO.getOwnerId());
			if (ownerOpt.isEmpty()) {
				model.addAttribute("errorMessage", messageSource.getMessage("msg.pet-controller.owner.notFound", null, locale));
				model.addAttribute("editMode", false);
				model.addAttribute("listOwners", ownerDAO.findAllByOrderByFullNameAsc().stream().map(OwnerMapper::toDTO).toList());
				return "views/pet/pet-form";
			}

			Pet pet = PetMapper.toEntity(petDTO, ownerOpt.get());
			petDAO.save(pet);
			return "redirect:/pets";
		} catch (Exception e) {
			logger.error("Error al crear la mascota: {}", e.getMessage(), e);
			model.addAttribute("errorMessage", messageSource.getMessage("msg.pet-controller.insert.error", null, locale));
			model.addAttribute("editMode", false);
			model.addAttribute("listOwners", ownerDAO.findAllByOrderByFullNameAsc().stream().map(OwnerMapper::toDTO).toList());
			return "views/pet/pet-form";
		}
	}

	@GetMapping("/edit")
	public String showEditForm(@RequestParam("id") Long id, Model model, RedirectAttributes redirectAttributes, Locale locale) {
		try {
			Optional<Pet> petOpt = petDAO.findById(id);
			if (petOpt.isEmpty()) {
				redirectAttributes.addFlashAttribute("errorMessage",
						messageSource.getMessage("msg.pet-controller.edit.notFound", null, locale));
				return "redirect:/pets";
			}
			Pet pet = petOpt.get();
			PetUpdateDTO petDTO = new PetUpdateDTO(
					pet.getId(),
					pet.getMicrochipCode(),
					pet.getName(),
					pet.getSpecies(),
					pet.getBreed(),
					pet.getBirthDate(),
					pet.getOwner().getId()
			);
			model.addAttribute("pet", petDTO);
			model.addAttribute("editMode", true);
			model.addAttribute("listOwners", ownerDAO.findAllByOrderByFullNameAsc().stream().map(OwnerMapper::toDTO).toList());
			return "views/pet/pet-form";
		} catch (Exception e) {
			logger.error("Error al cargar el formulario de mascota {}: {}", id, e.getMessage(), e);
			redirectAttributes.addFlashAttribute("errorMessage",
					messageSource.getMessage("msg.pet-controller.edit.error", null, locale));
			return "redirect:/pets";
		}
	}

	@PostMapping("/update")
	public String updatePet(@Valid @ModelAttribute("pet") PetUpdateDTO petDTO,
							BindingResult result,
							Model model,
							Locale locale) {
		if (result.hasErrors()) {
			model.addAttribute("editMode", true);
			model.addAttribute("listOwners", ownerDAO.findAllByOrderByFullNameAsc().stream().map(OwnerMapper::toDTO).toList());
			return "views/pet/pet-form";
		}
		try {
			Optional<Pet> petOpt = petDAO.findById(petDTO.getId());
			if (petOpt.isEmpty()) {
				model.addAttribute("errorMessage", messageSource.getMessage("msg.pet-controller.detail.notFound", null, locale));
				model.addAttribute("editMode", true);
				model.addAttribute("listOwners", ownerDAO.findAllByOrderByFullNameAsc().stream().map(OwnerMapper::toDTO).toList());
				return "views/pet/pet-form";
			}
			if (petDAO.existsByMicrochipCodeAndIdNot(petDTO.getMicrochipCode(), petDTO.getId())) {
				model.addAttribute("errorMessage", messageSource.getMessage("msg.pet-controller.update.microchipExist", null, locale));
				model.addAttribute("editMode", true);
				model.addAttribute("listOwners", ownerDAO.findAllByOrderByFullNameAsc().stream().map(OwnerMapper::toDTO).toList());
				return "views/pet/pet-form";
			}
			Optional<Owner> ownerOpt = ownerDAO.findById(petDTO.getOwnerId());
			if (ownerOpt.isEmpty()) {
				model.addAttribute("errorMessage", messageSource.getMessage("msg.pet-controller.owner.notFound", null, locale));
				model.addAttribute("editMode", true);
				model.addAttribute("listOwners", ownerDAO.findAllByOrderByFullNameAsc().stream().map(OwnerMapper::toDTO).toList());
				return "views/pet/pet-form";
			}

			Pet pet = petOpt.get();
			PetMapper.copyToExistingEntity(petDTO, pet, ownerOpt.get());
			petDAO.save(pet);
			return "redirect:/pets";
		} catch (Exception e) {
			logger.error("Error al actualizar la mascota {}: {}", petDTO.getId(), e.getMessage(), e);
			model.addAttribute("errorMessage", messageSource.getMessage("msg.pet-controller.update.error", null, locale));
			model.addAttribute("editMode", true);
			model.addAttribute("listOwners", ownerDAO.findAllByOrderByFullNameAsc().stream().map(OwnerMapper::toDTO).toList());
			return "views/pet/pet-form";
		}
	}

	@PostMapping("/delete")
	public String deletePet(@RequestParam("id") Long id, RedirectAttributes redirectAttributes, Locale locale) {
		try {
			Optional<Pet> petOpt = petDAO.findById(id);
			if (petOpt.isEmpty()) {
				redirectAttributes.addFlashAttribute("errorMessage",
						messageSource.getMessage("msg.pet-controller.detail.notFound", null, locale));
				return "redirect:/pets";
			}
			petDAO.deleteById(id);
			return "redirect:/pets";
		} catch (Exception e) {
			logger.error("Error al eliminar la mascota {}: {}", id, e.getMessage(), e);
			redirectAttributes.addFlashAttribute("errorMessage",
					messageSource.getMessage("msg.pet-controller.delete.error", null, locale));
			return "redirect:/pets";
		}
	}

	@GetMapping("/detail")
	public String showDetail(@RequestParam("id") Long id, Model model, RedirectAttributes redirectAttributes, Locale locale) {
		try {
			Optional<Pet> petOpt = petDAO.findById(id);
			if (petOpt.isEmpty()) {
				redirectAttributes.addFlashAttribute("errorMessage",
						messageSource.getMessage("msg.pet-controller.detail.notFound", null, locale));
				return "redirect:/pets";
			}
			PetDetailDTO dto = PetMapper.toDetailDTO(petOpt.get());
			model.addAttribute("pet", dto);
			return "views/pet/pet-detail";
		} catch (Exception e) {
			logger.error("Error al cargar el detalle de la mascota {}: {}", id, e.getMessage(), e);
			redirectAttributes.addFlashAttribute("errorMessage",
					messageSource.getMessage("msg.pet-controller.detail.error", null, locale));
			return "redirect:/pets";
		}
	}
}
