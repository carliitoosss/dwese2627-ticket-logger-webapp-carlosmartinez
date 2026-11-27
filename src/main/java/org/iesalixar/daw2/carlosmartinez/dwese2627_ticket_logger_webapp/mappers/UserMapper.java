package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.mappers;

import lombok.experimental.UtilityClass;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.UserCreateDTO;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.UserDTO;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.UserDetailDTO;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.UserUpdateDTO;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.entities.Role;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.entities.User;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.List;

@UtilityClass
public class UserMapper {

    public static UserDTO toDTO(User entity) {
        if (entity == null) {
            return null;
        }

        UserDTO dto = new UserDTO();
        dto.setId(entity.getId());
        dto.setEmail(entity.getEmail());
        dto.setActive(entity.isActive());
        dto.setRoles(entity.getRoles().stream().map(Role::getName).sorted().collect(Collectors.toCollection(java.util.LinkedHashSet::new)));

        return dto;
    }

    public static List<UserDTO> toDTOList(List<User> entities) {
        if (entities == null) {
            return List.of();
        }

        return entities.stream()
                .map(UserMapper::toDTO)
                .toList();
    }

    public static UserDetailDTO toDetailDTO(User entity) {
        if (entity == null) {
            return null;
        }

        UserDetailDTO dto = new UserDetailDTO();
        dto.setId(entity.getId());
        dto.setEmail(entity.getEmail());
        dto.setActive(entity.isActive());
        dto.setAccountNonLocked(entity.isAccountNonLocked());
        dto.setLastPasswordChange(entity.getLastPasswordChange());
        dto.setPasswordExpiresAt(entity.getPasswordExpiresAt());
        dto.setFailedLoginAttempts(entity.getFailedLoginAttempts());
        dto.setEmailVerified(entity.isEmailVerified());
        dto.setMustChangePassword(entity.isMustChangePassword());
        dto.setRoles(entity.getRoles().stream().map(Role::getName).sorted().collect(Collectors.toCollection(java.util.LinkedHashSet::new)));

        if (entity.getProfile() != null) {
            dto.setFirstName(entity.getProfile().getFirstName());
            dto.setLastName(entity.getProfile().getLastName());
            dto.setPhoneNumber(entity.getProfile().getPhoneNumber());
            dto.setProfileImage(entity.getProfile().getProfileImage());
            dto.setBio(entity.getProfile().getBio());
            dto.setLocale(entity.getProfile().getLocale());
        }

        return dto;
    }

    public static UserUpdateDTO toUpdateDTO(User entity) {
        if (entity == null) {
            return null;
        }

        UserUpdateDTO dto = new UserUpdateDTO();
        dto.setId(entity.getId());
        dto.setEmail(entity.getEmail());

        // La contraseña almacenada no se envía al formulario.
        dto.setPasswordHash(null);

        dto.setActive(entity.isActive());
        dto.setAccountNonLocked(entity.isAccountNonLocked());
        dto.setLastPasswordChange(entity.getLastPasswordChange());
        dto.setPasswordExpiresAt(entity.getPasswordExpiresAt());
        dto.setFailedLoginAttempts(entity.getFailedLoginAttempts());
        dto.setEmailVerified(entity.isEmailVerified());
        dto.setMustChangePassword(entity.isMustChangePassword());

        dto.setRoleIds(
                entity.getRoles().stream().map(Role::getId).collect(Collectors.toSet())
        );

        return dto;
    }

    public static User toEntity(UserCreateDTO dto) {
        if (dto == null) {
            return null;
        }

        User entity = new User();
        entity.setEmail(dto.getEmail());
        entity.setActive(dto.isActive());
        entity.setAccountNonLocked(dto.isAccountNonLocked());
        entity.setLastPasswordChange(dto.getLastPasswordChange());
        entity.setPasswordExpiresAt(dto.getPasswordExpiresAt());
        entity.setFailedLoginAttempts(dto.getFailedLoginAttempts());
        entity.setEmailVerified(dto.isEmailVerified());
        entity.setMustChangePassword(dto.isMustChangePassword());


        return entity;
    }

    public static void copyToExistingEntity(
            UserUpdateDTO dto,
            User entity
    ) {
        if (dto == null || entity == null) {
            return;
        }

        entity.setEmail(dto.getEmail());

        entity.setActive(dto.isActive());
        entity.setAccountNonLocked(dto.isAccountNonLocked());
        entity.setLastPasswordChange(dto.getLastPasswordChange());
        entity.setPasswordExpiresAt(dto.getPasswordExpiresAt());
        entity.setFailedLoginAttempts(dto.getFailedLoginAttempts());
        entity.setEmailVerified(dto.isEmailVerified());
        entity.setMustChangePassword(dto.isMustChangePassword());

    }
    public static User toEntity(UserCreateDTO dto, Set<Role> roles) {
        User entity = toEntity(dto);
        if (entity != null) entity.setRoles(new HashSet<>(roles));
        return entity;
    }

    public static User toEntity(UserUpdateDTO dto, Set<Role> roles) {
        if (dto == null) return null;
        User entity = new User();
        entity.setId(dto.getId());
        copyToExistingEntity(dto, entity);
        entity.setRoles(new HashSet<>(roles));
        return entity;
    }
}
