package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.repositories;

import java.util.Optional;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.entities.Region;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RegionRepository extends JpaRepository<Region, Long> {
    boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, Long id);

    @Query("select r from Region r left join fetch r.provinces where r.id = :id")
    Optional<Region> findDetailById(@Param("id") Long id);
}
