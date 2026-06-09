package org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dao.impl;

import lombok.RequiredArgsConstructor;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.dao.OwnerDAO;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.entities.Owner;
import org.iesalixar.daw2.franciscorodriguezpires.dwese2526_mascotas_duenos_webapp_franciscorodriguezpires.repositories.OwnerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class OwnerDAOImpl implements OwnerDAO {

	private final OwnerRepository ownerRepository;

	@Override
	@Transactional(readOnly = true)
	public Page<Owner> findAll(Pageable pageable) {
		return ownerRepository.findAll(pageable);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Owner> findById(Long id) {
		return ownerRepository.findById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Owner> findAllByOrderByFullNameAsc() {
		return ownerRepository.findAllByOrderByFullNameAsc();
	}

	@Override
	@Transactional
	public Owner save(Owner owner) {
		return ownerRepository.save(owner);
	}

	@Override
	@Transactional
	public void deleteById(Long id) {
		ownerRepository.deleteById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean existsByEmail(String email) {
		return ownerRepository.existsByEmail(email);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean existsByEmailAndIdNot(String email, Long id) {
		return ownerRepository.existsByEmailAndIdNot(email, id);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean existsByDocumentNumber(String documentNumber) {
		return ownerRepository.existsByDocumentNumber(documentNumber);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean existsByDocumentNumberAndIdNot(String documentNumber, Long id) {
		return ownerRepository.existsByDocumentNumberAndIdNot(documentNumber, id);
	}
}
