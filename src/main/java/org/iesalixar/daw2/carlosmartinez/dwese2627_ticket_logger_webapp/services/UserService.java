package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.services;

import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
public interface UserService {
    Page<UserDTO> list(Pageable pageable);
    UserUpdateDTO getForEdit(Long id);
    UserDetailDTO getDetail(Long id);
    void create(UserCreateDTO dto);
    void update(UserUpdateDTO dto);
    void delete(Long id);
}
