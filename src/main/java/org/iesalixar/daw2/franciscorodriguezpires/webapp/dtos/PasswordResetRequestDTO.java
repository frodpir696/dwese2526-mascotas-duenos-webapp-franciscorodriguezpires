package org.iesalixar.daw2.franciscorodriguezpires.webapp.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PasswordResetRequestDTO {

	@NotBlank(message = "{msg.password-reset.username.notBlank}")
	@Size(max = 120, message = "{msg.password-reset.username.size}")
	private String username;
}
