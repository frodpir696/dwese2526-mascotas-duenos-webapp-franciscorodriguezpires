package org.iesalixar.daw2.franciscorodriguezpires.webapp.services;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;

@Service
public class MailServiceImpl implements MailService {

	private static final Logger logger = LoggerFactory.getLogger(MailServiceImpl.class);

	@Autowired
	private JavaMailSender mailSender;

	@Autowired
	private MessageSource messageSource;

	@Autowired
	private SpringTemplateEngine templateEngine;

	@Value("${spring.mail.from:}")
	private String defaultFrom;

	@Override
	public void sendText(String to, String subject, String text) {
		send(to, subject, text, false);
	}

	@Override
	public void sendHtml(String to, String subject, String html) {
		send(to, subject, html, true);
	}

	@Override
	public void sendTemplate(String to,
							String subjectKey,
							String templateName,
							Map<String, Object> variables,
							Locale locale) {
		String subject = messageSource.getMessage(subjectKey, null, locale);
		Context context = new Context(locale);
		context.setVariables(variables);
		context.setVariable("subject", subject);
		context.setVariable("lang", locale.getLanguage());

		String html = templateEngine.process(templateName, context);
		send(to, subject, html, true);
	}

	private void send(String to, String subject, String body, boolean isHtml) {
		try {
			MimeMessage message = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message, StandardCharsets.UTF_8.name());

			if (defaultFrom != null && !defaultFrom.isBlank()) {
				helper.setFrom(defaultFrom);
			}

			helper.setTo(to);
			helper.setSubject(subject);
			helper.setText(body, isHtml);
			mailSender.send(message);
		} catch (MessagingException | MailException e) {
			logger.warn("No se ha podido enviar el correo a {} con asunto '{}': {}", to, subject, e.getMessage());
			logger.debug("Contenido del correo no enviado:\n{}", body, e);
		}
	}
}
