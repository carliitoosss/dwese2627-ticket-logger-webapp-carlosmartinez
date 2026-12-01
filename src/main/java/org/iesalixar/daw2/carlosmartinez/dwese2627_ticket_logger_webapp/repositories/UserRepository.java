package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.repositories;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.entities.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface UserRepository extends JpaRepository<User, Long> {
    @EntityGraph(attributePaths = "roles")
    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
    boolean existsByRoles_Id(Long roleId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<User> findOneByEmailIgnoreCase(String email);
}
