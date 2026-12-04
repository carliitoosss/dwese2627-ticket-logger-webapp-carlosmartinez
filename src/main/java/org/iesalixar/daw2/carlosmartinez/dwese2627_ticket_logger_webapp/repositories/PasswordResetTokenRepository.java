package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.repositories;

import jakarta.persistence.LockModeType;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.entities.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface PasswordResetTokenRepository
        extends JpaRepository<PasswordResetToken, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    @Query("select t.user.email from PasswordResetToken t where t.tokenHash = :tokenHash")
    Optional<String> findUserEmailByTokenHash(@Param("tokenHash") String tokenHash);

    @Modifying
    @Query("""
            update PasswordResetToken t
            set t.usedAt = :now
            where t.user.id = :userId and t.usedAt is null
            """)
    int invalidateAllActiveTokensForUser(@Param("userId") Long userId, @Param("now") LocalDateTime now);

    @Modifying
    @Query("""
            delete from PasswordResetToken t
            where t.expiresAt < :now or t.usedAt is not null
            """)
    int deleteOldTokens(@Param("now") LocalDateTime now);
}