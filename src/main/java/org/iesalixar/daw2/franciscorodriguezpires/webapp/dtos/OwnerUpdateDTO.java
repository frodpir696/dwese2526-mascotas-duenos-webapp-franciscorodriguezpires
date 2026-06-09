package org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OwnerUpdateDTO {

	@NotNull
	private Long id;

	@NotBlank(message = "{msg.owner.documentNumber.notBlank}")
	@Size(max = 20, message = "{msg.owner.documentNumber.size}")
	private String documentNumber;

	@NotBlank(message = "{msg.owner.fullName.notBlank}")
	@Size(max = 120, message = "{msg.owner.fullName.size}")
	private String fullName;

	@NotBlank(message = "{msg.owner.email.notBlank}")
	@Email(message = "{msg.owner.email.email}")
	@Size(max = 120, message = "{msg.owner.email.size}")
	private String email;

	@Size(max = 20, message = "{msg.owner.phoneNumber.size}")
	private String phoneNumber;

	@Size(max = 255, message = "{msg.owner.address.size}")
	private String address;
}
