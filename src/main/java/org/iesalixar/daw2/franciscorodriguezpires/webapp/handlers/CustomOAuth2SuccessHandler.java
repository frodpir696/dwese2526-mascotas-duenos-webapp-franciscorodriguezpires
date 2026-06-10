package org.iesalixar.daw2.franciscorodriguezpires.webapp.handlers;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class CustomOAuth2SuccessHandler implements AuthenticationSuccessHandler {

	private final JdbcUserDetailsManager userDetailsManager;

	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
			throws IOException, ServletException {
		OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
		String username = oAuth2User.getAttribute("login");

		UserDetails userDetails;
		if (username != null && userDetailsManager.userExists(username)) {
			userDetails = userDetailsManager.loadUserByUsername(username);
		} else {
			// Si el usuario de GitHub no existe en la BD, entra como ROLE_USER para poder ver
			// pero no modificar contenido.
			userDetails = org.springframework.security.core.userdetails.User.withUsername(username != null ? username : "github-user")
				.password("")
				.authorities(AuthorityUtils.createAuthorityList("ROLE_USER"))
				.build();
		}

		UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
			userDetails,
			null,
			userDetails.getAuthorities()
		);
		SecurityContextHolder.getContext().setAuthentication(auth);
		response.sendRedirect("/");
	}
}
