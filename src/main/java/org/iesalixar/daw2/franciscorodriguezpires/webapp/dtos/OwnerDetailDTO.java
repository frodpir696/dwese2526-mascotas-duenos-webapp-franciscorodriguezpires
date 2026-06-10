package org.iesalixar.daw2.franciscorodriguezpires.webapp.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OwnerDetailDTO {

	private Long id;
	private String documentNumber;
	private String fullName;
	private String email;
	private String phoneNumber;
	private String address;
	private List<PetDTO> pets = new ArrayList<>();
}
