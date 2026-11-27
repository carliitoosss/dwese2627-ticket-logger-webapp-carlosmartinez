package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.repositories;

import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
