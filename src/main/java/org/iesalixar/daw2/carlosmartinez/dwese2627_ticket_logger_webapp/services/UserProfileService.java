package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.services;

import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.UserProfileFormDTO;
import org.springframework.web.multipart.MultipartFile;
public interface UserProfileService {
    UserProfileFormDTO getForm(String email);
    void updateProfile(String email, UserProfileFormDTO dto, MultipartFile profileImageFile);
}
