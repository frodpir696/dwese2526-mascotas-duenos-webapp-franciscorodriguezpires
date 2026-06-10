package org.iesalixar.daw2.franciscorodriguezpires.webapp.dao;

import org.iesalixar.daw2.franciscorodriguezpires.webapp.entities.Owner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface OwnerDAO {

	Page<Owner> findAll(Pageable pageable);

	Optional<Owner> findById(Long id);

	List<Owner> findAllByOrderByFullNameAsc();

	Owner save(Owner owner);

	void deleteById(Long id);

	boolean existsByEmail(String email);

	boolean existsByEmailAndIdNot(String email, Long id);

	boolean existsByDocumentNumber(String documentNumber);

	boolean existsByDocumentNumberAndIdNot(String documentNumber, Long id);
}
