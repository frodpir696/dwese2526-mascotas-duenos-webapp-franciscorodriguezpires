package org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.repositories;

import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.entities.Pet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface PetRepository extends JpaRepository<Pet, Long> {

	boolean existsByMicrochipCode(String microchipCode);

	boolean existsByMicrochipCodeAndIdNot(String microchipCode, Long id);

	@EntityGraph(attributePaths = "owner")
	Page<Pet> findAll(Pageable pageable);

	@EntityGraph(attributePaths = "owner")
	Optional<Pet> findById(Long id);

	@EntityGraph(attributePaths = "owner")
	List<Pet> findAllByOwnerIdOrderByNameAsc(Long ownerId);

	long countByOwnerId(Long ownerId);
}
