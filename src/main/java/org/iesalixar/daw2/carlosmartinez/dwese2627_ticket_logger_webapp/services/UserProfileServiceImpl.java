package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.services;

import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.UserProfileFormDTO;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.entities.User;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.entities.UserProfile;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.mappers.UserProfileMapper;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.repositories.UserRepository;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.repositories.UserProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

@Service
@Transactional
public class UserProfileServiceImpl implements UserProfileService {
    private final UserRepository users;
    private final UserProfileRepository profiles;
    private final FileStorageService storage;

    public UserProfileServiceImpl(UserRepository users, UserProfileRepository profiles, FileStorageService storage) {
        this.users = users;
        this.profiles = profiles;
        this.storage = storage;
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileFormDTO getForm(String email) {
        User user = users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("user", "email", email));
        return UserProfileMapper.toFormDto(user, profiles.findById(user.getId()).orElse(null));
    }

    @Override
    public void updateProfile(String email, UserProfileFormDTO dto, MultipartFile file) {
        User user = users.findOneByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("user", "email", email));
        UserProfile profile = profiles.findById(user.getId()).orElse(null);
        String oldImage = profile == null ? null : profile.getProfileImage();
        dto.setProfileImage(oldImage);
        if (file != null && !file.isEmpty()) {
            String newImage = storage.saveFile(file);
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    if (status == STATUS_COMMITTED) {
                        storage.deleteFile(oldImage);
                    } else if (status == STATUS_ROLLED_BACK) {
                        storage.deleteFile(newImage);
                    }
                }
            });
            dto.setProfileImage(newImage);
        }
        if (profile == null) {
            profiles.save(UserProfileMapper.toNewEntity(dto, user));
        } else {
            UserProfileMapper.copyToExistingEntity(dto, profile);
        }
    }
}
