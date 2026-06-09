package org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dao.impl;

import lombok.RequiredArgsConstructor;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dao.PetDAO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.entities.Pet;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.repositories.PetRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class PetDAOImpl implements PetDAO {

	private final PetRepository petRepository;

	@Override
	@Transactional(readOnly = true)
	public Page<Pet> findAll(Pageable pageable) {
		return petRepository.findAll(pageable);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Pet> findById(Long id) {
		return petRepository.findById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Pet> findAllByOwnerIdOrderByNameAsc(Long ownerId) {
		return petRepository.findAllByOwnerIdOrderByNameAsc(ownerId);
	}

	@Override
	@Transactional(readOnly = true)
	public long countByOwnerId(Long ownerId) {
		return petRepository.countByOwnerId(ownerId);
	}

	@Override
	@Transactional
	public Pet save(Pet pet) {
		return petRepository.save(pet);
	}

	@Override
	@Transactional
	public void deleteById(Long id) {
		petRepository.deleteById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean existsByMicrochipCode(String microchipCode) {
		return petRepository.existsByMicrochipCode(microchipCode);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean existsByMicrochipCodeAndIdNot(String microchipCode, Long id) {
		return petRepository.existsByMicrochipCodeAndIdNot(microchipCode, id);
	}
}
