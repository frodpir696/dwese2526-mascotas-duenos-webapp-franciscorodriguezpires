package org.iesalixar.daw2.franciscorodriguezpires.webapp.services;

import org.iesalixar.daw2.franciscorodriguezpires.webapp.entities.PasswordResetToken;
import org.iesalixar.daw2.franciscorodriguezpires.webapp.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.franciscorodriguezpires.webapp.repositories.PasswordResetTokenRepository;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class PasswordResetServiceImpl implements PasswordResetService {

	private static final Logger logger = LoggerFactory.getLogger(PasswordResetServiceImpl.class);

	private static final int TOKEN_BYTES = 32;
	private static final int TOKEN_TTL_MINUTES = 45;

	private final JdbcUserDetailsManager userDetailsManager;
	private final PasswordResetTokenRepository tokenRepository;
	private final PasswordEncoder passwordEncoder;
	private final AppUrlService appUrlService;
	private final MailService mailService;

	public PasswordResetServiceImpl(@Lazy JdbcUserDetailsManager userDetailsManager,
									PasswordResetTokenRepository tokenRepository,
									PasswordEncoder passwordEncoder,
									AppUrlService appUrlService,
									MailService mailService) {
		this.userDetailsManager = userDetailsManager;
		this.tokenRepository = tokenRepository;
		this.passwordEncoder = passwordEncoder;
		this.appUrlService = appUrlService;
		this.mailService = mailService;
	}

	@Transactional
	@Override
	public String requestPasswordReset(String username, String requestIp, String userAgent) {
		if (username == null || username.isBlank() || !userDetailsManager.userExists(username)) {
			throw new ResourceNotFoundException("user", "username", username);
		}

		LocalDateTime now = LocalDateTime.now();
		tokenRepository.invalidateAllActiveTokensForUsername(username, now);

		String rawToken = generateSecureToken();
		PasswordResetToken token = new PasswordResetToken(
			null,
			username,
			sha256Hex(rawToken),
			now.plusMinutes(TOKEN_TTL_MINUTES),
			null,
			now,
			requestIp,
			safeTruncate(userAgent, 255)
		);
		tokenRepository.save(token);

		String resetUrl = appUrlService.buildResetUrl(rawToken);
		logger.info("Password reset URL generado para {}: {}", username, resetUrl);
		Locale locale = LocaleContextHolder.getLocale();
		String recipient = resolveRecipient(username);
		mailService.sendTemplate(
			recipient,
			"mail.passwordreset.subject",
			"mail/password-reset",
			Map.of(
				"resetUrl", resetUrl,
				"ttlMinutes", TOKEN_TTL_MINUTES
			),
			locale
		);

		return resetUrl;
	}

	@Transactional
	@Override
	public void resetPassword(String rawToken, String newPassword) {
		LocalDateTime now = LocalDateTime.now();
		String tokenHash = sha256Hex(rawToken);

		PasswordResetToken token = tokenRepository.findByTokenHash(tokenHash)
			.orElseThrow(() -> new ResourceNotFoundException("password_reset_token", "token_hash", tokenHash));

		if (token.isUsed() || token.isExpired()) {
			throw new ResourceNotFoundException("password_reset_token", "token_hash", tokenHash);
		}

		UserDetails currentUser = userDetailsManager.loadUserByUsername(token.getUsername());
		User updatedUser = new User(
			currentUser.getUsername(),
			passwordEncoder.encode(newPassword),
			currentUser.getAuthorities()
		);
		userDetailsManager.updateUser(updatedUser);

		token.setUsedAt(now);
		tokenRepository.save(token);
	}

	private String generateSecureToken() {
		byte[] bytes = new byte[TOKEN_BYTES];
		new SecureRandom().nextBytes(bytes);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
	}

	private String sha256Hex(String raw) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] digest = md.digest(raw.getBytes(StandardCharsets.UTF_8));
			StringBuilder sb = new StringBuilder();
			for (byte b : digest) {
				sb.append(String.format("%02x", b));
			}
			return sb.toString();
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}

	private String safeTruncate(String value, int max) {
		if (value == null) {
			return null;
		}
		return value.length() <= max ? value : value.substring(0, max);
	}

	private String resolveRecipient(String username) {
		if (username.contains("@")) {
			return username;
		}
		return username + "@app.local";
	}
}
