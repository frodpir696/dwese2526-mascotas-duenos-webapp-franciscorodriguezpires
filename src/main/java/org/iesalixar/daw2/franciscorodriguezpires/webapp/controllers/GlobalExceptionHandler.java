package org.iesalixar.daw2.franciscorodriguezpires.webapp.controllers;

import jakarta.servlet.http.HttpServletResponse;
import org.iesalixar.daw2.franciscorodriguezpires.webapp.exceptions.DuplicateResourceException;
import org.iesalixar.daw2.franciscorodriguezpires.webapp.exceptions.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.Locale;
import org.springframework.ui.Model;

@ControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	private final MessageSource messageSource;

	public GlobalExceptionHandler(MessageSource messageSource) {
		this.messageSource = messageSource;
	}

	@ExceptionHandler(AccessDeniedException.class)
	public String handleAccessDenied(AccessDeniedException ex, Model model, HttpServletRequest request, HttpServletResponse response, Locale locale) {
		logger.warn("Acceso denegado: {}", ex.getMessage());
		response.setStatus(403);
		model.addAttribute("status", 403);
		model.addAttribute("error", messageSource.getMessage("msg.error.403.title", null, locale));
		model.addAttribute("message", messageSource.getMessage("msg.error.403.detail", null, locale));
		model.addAttribute("path", request.getRequestURI());
		model.addAttribute("timestamp", LocalDateTime.now());
		return "error/403";
	}

	@ExceptionHandler(ResourceNotFoundException.class)
	public String handleResourceNotFound(ResourceNotFoundException ex, Model model, HttpServletRequest request, HttpServletResponse response, Locale locale) {
		logger.warn("Recurso no encontrado: {}", ex.getMessage());
		response.setStatus(404);
		model.addAttribute("status", 404);
		model.addAttribute("error", messageSource.getMessage("msg.error.404.title", null, locale));
		model.addAttribute("message", ex.getMessage());
		model.addAttribute("path", request.getRequestURI());
		model.addAttribute("timestamp", LocalDateTime.now());
		return "error/404";
	}

	@ExceptionHandler(DuplicateResourceException.class)
	public String handleDuplicateResource(DuplicateResourceException ex, Model model, HttpServletRequest request, HttpServletResponse response, Locale locale) {
		logger.warn("Recurso duplicado: {}", ex.getMessage());
		response.setStatus(500);
		model.addAttribute("status", 500);
		model.addAttribute("error", messageSource.getMessage("msg.error.500.title", null, locale));
		model.addAttribute("message", ex.getMessage());
		model.addAttribute("path", request.getRequestURI());
		model.addAttribute("timestamp", LocalDateTime.now());
		return "error/500";
	}
}
