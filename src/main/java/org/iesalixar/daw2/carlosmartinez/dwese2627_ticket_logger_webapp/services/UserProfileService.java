package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.services;

import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.UserProfileFormDTO;
import org.springframework.web.multipart.MultipartFile;
public interface UserProfileService {
    UserProfileFormDTO getForm(Long userId);
    void updateProfile(Long userId, UserProfileFormDTO dto, MultipartFile profileImageFile);
}
