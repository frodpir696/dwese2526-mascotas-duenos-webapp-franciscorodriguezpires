package org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.mappers;

import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dtos.OwnerCreateDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dtos.OwnerDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dtos.OwnerDetailDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dtos.OwnerUpdateDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dtos.PetDTO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.entities.Owner;

import java.util.List;

public final class OwnerMapper {

	private OwnerMapper() {
	}

	public static OwnerDTO toDTO(Owner owner) {
		if (owner == null) {
			return null;
		}
		return new OwnerDTO(
				owner.getId(),
				owner.getDocumentNumber(),
				owner.getFullName(),
				owner.getEmail(),
				owner.getPhoneNumber()
		);
	}

	public static OwnerDetailDTO toDetailDTO(Owner owner, List<PetDTO> pets) {
		if (owner == null) {
			return null;
		}
		return new OwnerDetailDTO(
				owner.getId(),
				owner.getDocumentNumber(),
				owner.getFullName(),
				owner.getEmail(),
				owner.getPhoneNumber(),
				owner.getAddress(),
				pets
		);
	}

	public static OwnerCreateDTO toCreateDTO(Owner owner) {
		if (owner == null) {
			return null;
		}
		return new OwnerCreateDTO(
				owner.getDocumentNumber(),
				owner.getFullName(),
				owner.getEmail(),
				owner.getPhoneNumber(),
				owner.getAddress()
		);
	}

	public static OwnerUpdateDTO toUpdateDTO(Owner owner) {
		if (owner == null) {
			return null;
		}
		return new OwnerUpdateDTO(
				owner.getId(),
				owner.getDocumentNumber(),
				owner.getFullName(),
				owner.getEmail(),
				owner.getPhoneNumber(),
				owner.getAddress()
		);
	}

	public static Owner toEntity(OwnerCreateDTO dto) {
		if (dto == null) {
			return null;
		}
		return new Owner(
				dto.getDocumentNumber(),
				dto.getFullName(),
				dto.getEmail(),
				dto.getPhoneNumber(),
				dto.getAddress()
		);
	}

	public static Owner toEntity(OwnerUpdateDTO dto) {
		if (dto == null) {
			return null;
		}
		Owner owner = new Owner();
		owner.setId(dto.getId());
		owner.setDocumentNumber(dto.getDocumentNumber());
		owner.setFullName(dto.getFullName());
		owner.setEmail(dto.getEmail());
		owner.setPhoneNumber(dto.getPhoneNumber());
		owner.setAddress(dto.getAddress());
		return owner;
	}

	public static void copyToExistingEntity(OwnerUpdateDTO dto, Owner owner) {
		owner.setDocumentNumber(dto.getDocumentNumber());
		owner.setFullName(dto.getFullName());
		owner.setEmail(dto.getEmail());
		owner.setPhoneNumber(dto.getPhoneNumber());
		owner.setAddress(dto.getAddress());
	}
}
