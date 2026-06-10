package org.iesalixar.daw2.franciscorodriguezpires.webapp.services;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AppUrlServiceImpl implements AppUrlService {

	@Value("${app.public-base-url}")
	private String publicBaseUrl;

	@Value("${app.password-reset.path:/login/reset-password}")
	private String resetPath;

	@Override
	public String buildResetUrl(String rawToken) {
		return buildUrl(resetPath, Map.of("token", rawToken));
	}

	@Override
	public String buildUrl(String path, Map<String, String> queryParams) {
		UriComponentsBuilder builder = UriComponentsBuilder
			.fromUriString(trimTrailingSlash(publicBaseUrl))
			.path(ensureLeadingSlash(path));

		if (queryParams != null) {
			queryParams.forEach(builder::queryParam);
		}
		return builder.build(true).toUriString();
	}

	private String trimTrailingSlash(String value) {
		if (value == null || value.isBlank()) {
			throw new IllegalStateException("app.public-base-url no está configurada.");
		}
		return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
	}

	private String ensureLeadingSlash(String value) {
		if (value == null || value.isBlank()) {
			return "/";
		}
		return value.startsWith("/") ? value : "/" + value;
	}
}
