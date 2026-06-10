package org.iesalixar.daw2.franciscorodriguezpires.webapp.controllers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.iesalixar.daw2.franciscorodriguezpires.webapp.dtos.PasswordResetDTO;
import org.iesalixar.daw2.franciscorodriguezpires.webapp.dtos.PasswordResetRequestDTO;
import org.iesalixar.daw2.franciscorodriguezpires.webapp.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.franciscorodriguezpires.webapp.services.PasswordResetService;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/login")
public class PasswordResetController {

	private final PasswordResetService passwordResetService;
	private final MessageSource messageSource;

	public PasswordResetController(PasswordResetService passwordResetService, MessageSource messageSource) {
		this.passwordResetService = passwordResetService;
		this.messageSource = messageSource;
	}

	@GetMapping("/forgot-password")
	public String showForgotPasswordForm(Model model) {
		model.addAttribute("dto", new PasswordResetRequestDTO());
		return "views/reset-password/forgot-password";
	}

	@PostMapping("/forgot")
	public String handleForgotPassword(@Valid @ModelAttribute("dto") PasswordResetRequestDTO dto,
									   BindingResult result,
									   HttpServletRequest request,
									   RedirectAttributes redirectAttributes) {
		if (result.hasErrors()) {
			return "views/reset-password/forgot-password";
		}

		String ip = request.getRemoteAddr();
		String userAgent = request.getHeader("User-Agent");

		try {
			passwordResetService.requestPasswordReset(dto.getUsername(), ip, userAgent);
		} catch (ResourceNotFoundException ex) {
			// No revelamos si el usuario existe o no.
		}

		String msg = messageSource.getMessage("msg.password-reset.request.sent", null, LocaleContextHolder.getLocale());
		redirectAttributes.addFlashAttribute("successMessage", msg);
		return "redirect:/login/forgot-password";
	}

	@GetMapping("/reset-password")
	public String showResetPasswordForm(@RequestParam("token") String token, Model model) {
		PasswordResetDTO dto = new PasswordResetDTO();
		dto.setToken(token);
		model.addAttribute("dto", dto);
		return "views/reset-password/reset-password";
	}

	@PostMapping("/reset-password")
	public String handleResetPassword(@Valid @ModelAttribute("dto") PasswordResetDTO dto,
									  BindingResult result,
									  RedirectAttributes redirectAttributes) {
		if (!result.hasFieldErrors("newPassword")
				&& !result.hasFieldErrors("confirmPassword")
				&& dto.getNewPassword() != null
				&& dto.getConfirmPassword() != null
				&& !dto.getNewPassword().equals(dto.getConfirmPassword())) {
			result.rejectValue("confirmPassword", "msg.password-reset.mismatch");
		}

		if (result.hasErrors()) {
			return "views/reset-password/reset-password";
		}

		try {
			passwordResetService.resetPassword(dto.getToken(), dto.getNewPassword());
		} catch (ResourceNotFoundException ex) {
			String msg = messageSource.getMessage("msg.password-reset.invalid", null, LocaleContextHolder.getLocale());
			redirectAttributes.addFlashAttribute("errorMessage", msg);
			return "redirect:/login/forgot-password";
		}

		String msg = messageSource.getMessage("msg.password-reset.success", null, LocaleContextHolder.getLocale());
		redirectAttributes.addFlashAttribute("successMessage", msg);
		return "redirect:/login";
	}
}
