package org.iesalixar.daw2.franciscorodriguezpires.webapp.repositories;

import org.iesalixar.daw2.franciscorodriguezpires.webapp.entities.Owner;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OwnerRepository extends JpaRepository<Owner, Long> {

	boolean existsByEmail(String email);

	boolean existsByEmailAndIdNot(String email, Long id);

	boolean existsByDocumentNumber(String documentNumber);

	boolean existsByDocumentNumberAndIdNot(String documentNumber, Long id);

	List<Owner> findAllByOrderByFullNameAsc();
}
