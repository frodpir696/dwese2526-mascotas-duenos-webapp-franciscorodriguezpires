package org.iesalixar.daw2.franciscorodriguezpires.webapp.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PetDetailDTO {

	private Long id;
	private String microchipCode;
	private String name;
	private String species;
	private String breed;
	private LocalDate birthDate;
	private Long ownerId;
	private String ownerDocumentNumber;
	private String ownerFullName;
	private String ownerEmail;
	private String ownerPhoneNumber;
	private String ownerAddress;
}
