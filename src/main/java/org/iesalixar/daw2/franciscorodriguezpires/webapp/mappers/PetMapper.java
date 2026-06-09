package org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.mappers;

import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dtos.PetCreateDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dtos.PetDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dtos.PetDetailDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dtos.PetUpdateDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.entities.Owner;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.entities.Pet;

public final class PetMapper {

	private PetMapper() {
	}

	public static PetDTO toDTO(Pet pet) {
		if (pet == null) {
			return null;
		}
		return new PetDTO(
				pet.getId(),
				pet.getMicrochipCode(),
				pet.getName(),
				pet.getSpecies(),
				pet.getBirthDate(),
				pet.getOwner() != null ? pet.getOwner().getId() : null,
				pet.getOwner() != null ? pet.getOwner().getFullName() : null
		);
	}

	public static PetDetailDTO toDetailDTO(Pet pet) {
		if (pet == null) {
			return null;
		}
		Owner owner = pet.getOwner();
		return new PetDetailDTO(
				pet.getId(),
				pet.getMicrochipCode(),
				pet.getName(),
				pet.getSpecies(),
				pet.getBreed(),
				pet.getBirthDate(),
				owner != null ? owner.getId() : null,
				owner != null ? owner.getDocumentNumber() : null,
				owner != null ? owner.getFullName() : null,
				owner != null ? owner.getEmail() : null,
				owner != null ? owner.getPhoneNumber() : null,
				owner != null ? owner.getAddress() : null
		);
	}

	public static Pet toEntity(PetCreateDTO dto, Owner owner) {
		if (dto == null) {
			return null;
		}
		return new Pet(
				dto.getMicrochipCode(),
				dto.getName(),
				dto.getSpecies(),
				dto.getBreed(),
				dto.getBirthDate(),
				owner
		);
	}

	public static Pet toEntity(PetUpdateDTO dto, Owner owner) {
		if (dto == null) {
			return null;
		}
		Pet pet = new Pet();
		pet.setId(dto.getId());
		pet.setMicrochipCode(dto.getMicrochipCode());
		pet.setName(dto.getName());
		pet.setSpecies(dto.getSpecies());
		pet.setBreed(dto.getBreed());
		pet.setBirthDate(dto.getBirthDate());
		pet.setOwner(owner);
		return pet;
	}

	public static void copyToExistingEntity(PetUpdateDTO dto, Pet pet, Owner owner) {
		pet.setMicrochipCode(dto.getMicrochipCode());
		pet.setName(dto.getName());
		pet.setSpecies(dto.getSpecies());
		pet.setBreed(dto.getBreed());
		pet.setBirthDate(dto.getBirthDate());
		pet.setOwner(owner);
	}
}
