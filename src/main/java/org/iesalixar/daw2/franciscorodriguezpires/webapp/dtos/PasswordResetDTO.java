package org.iesalixar.daw2.franciscorodriguezpires.webapp.dtos;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PasswordResetDTO {

	@NotBlank(message = "{msg.password-reset.token.notBlank}")
	private String token;

	@NotBlank(message = "{msg.password-reset.newPassword.notBlank}")
	private String newPassword;

	@NotBlank(message = "{msg.password-reset.confirmPassword.notBlank}")
	private String confirmPassword;
}
