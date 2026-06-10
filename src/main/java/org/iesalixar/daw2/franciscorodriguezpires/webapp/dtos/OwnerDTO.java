package org.iesalixar.daw2.franciscorodriguezpires.webapp.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OwnerDTO {

	private Long id;
	private String documentNumber;
	private String fullName;
	private String email;
	private String phoneNumber;
}
