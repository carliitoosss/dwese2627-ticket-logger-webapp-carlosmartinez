package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.services;

import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
public interface RoleService {
    Page<RoleDTO> list(Pageable pageable);
    RoleUpdateDTO getForEdit(Long id);
    RoleDetailDTO getDetail(Long id);
    void create(RoleCreateDTO dto);
    void update(RoleUpdateDTO dto);
    void delete(Long id);
    List<RoleDTO> listAll();
}
