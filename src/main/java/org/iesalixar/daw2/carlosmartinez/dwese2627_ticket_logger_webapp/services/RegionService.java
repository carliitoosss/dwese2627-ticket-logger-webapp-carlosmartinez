package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.services;

import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface RegionService {
    Page<RegionDTO> list(Pageable pageable);
    RegionUpdateDTO getForEdit(Long id);
    void create(RegionCreateDTO dto);
    void update(RegionUpdateDTO dto);
    void delete(Long id);
    RegionDetailDTO getDetail(Long id);
    List<RegionDTO> listAll();
}
