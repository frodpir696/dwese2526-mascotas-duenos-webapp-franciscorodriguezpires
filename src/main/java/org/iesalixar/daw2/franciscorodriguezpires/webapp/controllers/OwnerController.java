package org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dao.OwnerDAO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dao.PetDAO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dtos.OwnerCreateDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dtos.OwnerDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dtos.OwnerDetailDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dtos.OwnerUpdateDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dtos.PetDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.entities.Owner;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Controller
@RequestMapping("/owners")
@RequiredArgsConstructor
public class OwnerController {

	private static final Logger logger = LoggerFactory.getLogger(OwnerController.class);

	private final OwnerDAO ownerDAO;
	private final PetDAO petDAO;
	private final MessageSource messageSource;

	@GetMapping
	public String listOwners(@PageableDefault(size = 10, sort = "fullName", direction = Sort.Direction.ASC) Pageable pageable,
							 Model model,
							 Locale locale) {
		try {
			Page<OwnerDTO> page = ownerDAO.findAll(pageable).map(OwnerMapper::toDTO);
			model.addAttribute("page", page);

			String sortParam = "fullName,asc";
			if (page.getSort().isSorted()) {
				Sort.Order order = page.getSort().iterator().next();
				sortParam = order.getProperty() + "," + order.getDirection().name().toLowerCase();
			}
			model.addAttribute("sortParam", sortParam);
		} catch (Exception e) {
			logger.error("Error al listar los dueños: {}", e.getMessage(), e);
			model.addAttribute("page", Page.empty(pageable));
			model.addAttribute("sortParam", "fullName,asc");
			model.addAttribute("errorMessage", messageSource.getMessage("msg.owner-controller.list.error", null, locale));
		}
		return "views/owner/owner-list";
	}

	@GetMapping("/detail")
	public String showDetail(@RequestParam("id") Long id, Model model, RedirectAttributes redirectAttributes, Locale locale) {
		try {
			Optional<Owner> ownerOpt = ownerDAO.findById(id);
			if (ownerOpt.isEmpty()) {
				redirectAttributes.addFlashAttribute("errorMessage",
						messageSource.getMessage("msg.owner-controller.detail.notFound", null, locale));
				return "redirect:/owners";
			}

			Owner owner = ownerOpt.get();
			List<PetDTO> pets = petDAO.findAllByOwnerIdOrderByNameAsc(id).stream()
					.map(PetMapper::toDTO)
					.toList();
			OwnerDetailDTO dto = OwnerMapper.toDetailDTO(owner, pets);
			model.addAttribute("owner", dto);
			return "views/owner/owner-detail";
		} catch (Exception e) {
			logger.error("Error al cargar el detalle del dueño {}: {}", id, e.getMessage(), e);
			redirectAttributes.addFlashAttribute("errorMessage",
					messageSource.getMessage("msg.owner-controller.detail.error", null, locale));
			return "redirect:/owners";
		}
	}

	@GetMapping("/new")
	public String showNewForm(Model model) {
		model.addAttribute("owner", new OwnerCreateDTO());
		model.addAttribute("editMode", false);
		return "views/owner/owner-form";
	}

	@PostMapping("/insert")
	public String insertOwner(@Valid @ModelAttribute("owner") OwnerCreateDTO ownerDTO,
							  BindingResult result,
							  Model model,
							  Locale locale) {
		if (result.hasErrors()) {
			model.addAttribute("editMode", false);
			return "views/owner/owner-form";
		}
		try {
			if (ownerDAO.existsByDocumentNumber(ownerDTO.getDocumentNumber())) {
				model.addAttribute("errorMessage", messageSource.getMessage("msg.owner-controller.insert.documentExist", null, locale));
				model.addAttribute("editMode", false);
				return "views/owner/owner-form";
			}
			if (ownerDAO.existsByEmail(ownerDTO.getEmail())) {
				model.addAttribute("errorMessage", messageSource.getMessage("msg.owner-controller.insert.emailExist", null, locale));
				model.addAttribute("editMode", false);
				return "views/owner/owner-form";
			}

			Owner owner = OwnerMapper.toEntity(ownerDTO);
			ownerDAO.save(owner);
			return "redirect:/owners";
		} catch (Exception e) {
			logger.error("Error al crear el dueño: {}", e.getMessage(), e);
			model.addAttribute("errorMessage", messageSource.getMessage("msg.owner-controller.insert.error", null, locale));
			model.addAttribute("editMode", false);
			return "views/owner/owner-form";
		}
	}

	@GetMapping("/edit")
	public String showEditForm(@RequestParam("id") Long id, Model model, RedirectAttributes redirectAttributes, Locale locale) {
		try {
			Optional<Owner> ownerOpt = ownerDAO.findById(id);
			if (ownerOpt.isEmpty()) {
				redirectAttributes.addFlashAttribute("errorMessage",
						messageSource.getMessage("msg.owner-controller.edit.notFound", null, locale));
				return "redirect:/owners";
			}

			model.addAttribute("owner", OwnerMapper.toUpdateDTO(ownerOpt.get()));
			model.addAttribute("editMode", true);
			return "views/owner/owner-form";
		} catch (Exception e) {
			logger.error("Error al cargar el formulario de dueño {}: {}", id, e.getMessage(), e);
			redirectAttributes.addFlashAttribute("errorMessage",
					messageSource.getMessage("msg.owner-controller.edit.error", null, locale));
			return "redirect:/owners";
		}
	}

	@PostMapping("/update")
	public String updateOwner(@Valid @ModelAttribute("owner") OwnerUpdateDTO ownerDTO,
							  BindingResult result,
							  Model model,
							  Locale locale) {
		if (result.hasErrors()) {
			model.addAttribute("editMode", true);
			return "views/owner/owner-form";
		}
		try {
			Optional<Owner> ownerOpt = ownerDAO.findById(ownerDTO.getId());
			if (ownerOpt.isEmpty()) {
				model.addAttribute("errorMessage", messageSource.getMessage("msg.owner-controller.edit.notFound", null, locale));
				model.addAttribute("editMode", true);
				return "views/owner/owner-form";
			}
			if (ownerDAO.existsByDocumentNumberAndIdNot(ownerDTO.getDocumentNumber(), ownerDTO.getId())) {
				model.addAttribute("errorMessage", messageSource.getMessage("msg.owner-controller.update.documentExist", null, locale));
				model.addAttribute("editMode", true);
				return "views/owner/owner-form";
			}
			if (ownerDAO.existsByEmailAndIdNot(ownerDTO.getEmail(), ownerDTO.getId())) {
				model.addAttribute("errorMessage", messageSource.getMessage("msg.owner-controller.update.emailExist", null, locale));
				model.addAttribute("editMode", true);
				return "views/owner/owner-form";
			}

			Owner owner = ownerOpt.get();
			OwnerMapper.copyToExistingEntity(ownerDTO, owner);
			ownerDAO.save(owner);
			return "redirect:/owners";
		} catch (Exception e) {
			logger.error("Error al actualizar el dueño {}: {}", ownerDTO.getId(), e.getMessage(), e);
			model.addAttribute("errorMessage", messageSource.getMessage("msg.owner-controller.update.error", null, locale));
			model.addAttribute("editMode", true);
			return "views/owner/owner-form";
		}
	}

	@PostMapping("/delete")
	public String deleteOwner(@RequestParam("id") Long id, RedirectAttributes redirectAttributes, Locale locale) {
		try {
			Optional<Owner> ownerOpt = ownerDAO.findById(id);
			if (ownerOpt.isEmpty()) {
				redirectAttributes.addFlashAttribute("errorMessage",
						messageSource.getMessage("msg.owner-controller.detail.notFound", null, locale));
				return "redirect:/owners";
			}
			if (petDAO.countByOwnerId(id) > 0) {
				redirectAttributes.addFlashAttribute("errorMessage",
						messageSource.getMessage("msg.owner-controller.delete.hasPets", null, locale));
				return "redirect:/owners";
			}
			ownerDAO.deleteById(id);
			return "redirect:/owners";
		} catch (Exception e) {
			logger.error("Error al eliminar el dueño {}: {}", id, e.getMessage(), e);
			redirectAttributes.addFlashAttribute("errorMessage",
					messageSource.getMessage("msg.owner-controller.delete.error", null, locale));
			return "redirect:/owners";
		}
	}
}
