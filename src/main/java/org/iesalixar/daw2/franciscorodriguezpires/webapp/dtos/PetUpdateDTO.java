package org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PetUpdateDTO {

	@NotNull
	private Long id;

	@NotBlank(message = "{msg.pet.microchip.notBlank}")
	@Size(max = 30, message = "{msg.pet.microchip.size}")
	private String microchipCode;

	@NotBlank(message = "{msg.pet.name.notBlank}")
	@Size(max = 100, message = "{msg.pet.name.size}")
	private String name;

	@NotBlank(message = "{msg.pet.species.notBlank}")
	@Size(max = 50, message = "{msg.pet.species.size}")
	private String species;

	@Size(max = 80, message = "{msg.pet.breed.size}")
	private String breed;

	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate birthDate;

	@NotNull(message = "{msg.pet.owner.notNull}")
	private Long ownerId;
}
