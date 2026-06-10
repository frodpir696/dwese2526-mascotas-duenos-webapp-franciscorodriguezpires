package org.iesalixar.daw2.franciscorodriguezpires.webapp.repositories;

import org.iesalixar.daw2.franciscorodriguezpires.webapp.entities.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

	Optional<PasswordResetToken> findByTokenHash(String tokenHash);

	@Modifying
	@Query("update PasswordResetToken t set t.usedAt = :now where t.username = :username and t.usedAt is null")
	int invalidateAllActiveTokensForUsername(@Param("username") String username, @Param("now") LocalDateTime now);

	@Modifying
	@Query("delete from PasswordResetToken t where t.expiresAt < :now or t.usedAt is not null")
	int deleteOldTokens(@Param("now") LocalDateTime now);
}
