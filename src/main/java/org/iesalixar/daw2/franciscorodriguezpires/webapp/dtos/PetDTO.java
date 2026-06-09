package org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PetDTO {

	private Long id;
	private String microchipCode;
	private String name;
	private String species;
	private LocalDate birthDate;
	private Long ownerId;
	private String ownerFullName;
}
