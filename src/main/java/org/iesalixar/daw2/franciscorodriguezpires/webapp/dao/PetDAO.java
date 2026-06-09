package org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dao;

import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.entities.Pet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface PetDAO {

	Page<Pet> findAll(Pageable pageable);

	Optional<Pet> findById(Long id);

	List<Pet> findAllByOwnerIdOrderByNameAsc(Long ownerId);

	long countByOwnerId(Long ownerId);

	Pet save(Pet pet);

	void deleteById(Long id);

	boolean existsByMicrochipCode(String microchipCode);

	boolean existsByMicrochipCodeAndIdNot(String microchipCode, Long id);
}
