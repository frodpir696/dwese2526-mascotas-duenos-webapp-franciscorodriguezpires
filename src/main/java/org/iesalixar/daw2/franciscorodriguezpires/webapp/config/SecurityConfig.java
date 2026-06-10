package org.iesalixar.daw2.franciscorodriguezpires.webapp.config;

import javax.sql.DataSource;
import org.iesalixar.daw2.franciscorodriguezpires.webapp.handlers.CustomOAuth2FailureHandler;
import org.iesalixar.daw2.franciscorodriguezpires.webapp.handlers.CustomOAuth2SuccessHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http,
												CustomOAuth2SuccessHandler customOAuth2SuccessHandler,
												CustomOAuth2FailureHandler customOAuth2FailureHandler) throws Exception {
		http
			.authorizeHttpRequests(auth -> auth
				.requestMatchers("/", "/login", "/login/**", "/error", "/css/**", "/js/**", "/images/**", "/oauth2/**").permitAll()
				.anyRequest().authenticated()
			)
			.exceptionHandling(ex -> ex.accessDeniedHandler((request, response, accessDeniedException) ->
				response.sendError(403)
			))
			.formLogin(form -> form
				.loginPage("/login")
				.defaultSuccessUrl("/", true)
				.permitAll()
			)
			.oauth2Login(oauth2 -> oauth2
				.loginPage("/login")
				.successHandler(customOAuth2SuccessHandler)
				.failureHandler(customOAuth2FailureHandler)
				.defaultSuccessUrl("/", true)
				.permitAll()
			)
			.logout(logout -> logout
				.logoutSuccessUrl("/login?logout")
				.permitAll()
			);

		return http.build();
	}

	@Bean
	public JdbcUserDetailsManager userDetailsService(DataSource dataSource) {
		return new JdbcUserDetailsManager(dataSource);
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}
