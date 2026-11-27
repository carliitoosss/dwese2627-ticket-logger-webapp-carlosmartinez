package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.mappers;

import lombok.experimental.UtilityClass;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.RoleCreateDTO;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.RoleDTO;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.RoleDetailDTO;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.RoleUpdateDTO;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.entities.Role;

import java.util.List;
import java.util.Collection;

@UtilityClass
public class RoleMapper {

    public static RoleDTO toDTO(Role entity) {
        if (entity == null) {
            return null;
        }

        return new RoleDTO(
                entity.getId(),
                entity.getName(),
                entity.getDisplayName(),
                entity.getDescription()
        );
    }

    public static List<RoleDTO> toDTOList(Collection<Role> entities) {
        if (entities == null) {
            return List.of();
        }

        return entities.stream()
                .map(RoleMapper::toDTO)
                .toList();
    }

    public static RoleDetailDTO toDetailDTO(Role entity) {
        if (entity == null) {
            return null;
        }

        return new RoleDetailDTO(
                entity.getId(),
                entity.getName(),
                entity.getDisplayName(),
                entity.getDescription()
        );
    }

    public static RoleUpdateDTO toUpdateDTO(Role entity) {
        if (entity == null) {
            return null;
        }

        return new RoleUpdateDTO(
                entity.getId(),
                entity.getName(),
                entity.getDisplayName(),
                entity.getDescription()
        );
    }

    public static Role toEntity(RoleCreateDTO dto) {
        if (dto == null) {
            return null;
        }

        Role entity = new Role();
        entity.setName(dto.getName());
        entity.setDisplayName(dto.getDisplayName());
        entity.setDescription(dto.getDescription());

        return entity;
    }

    public static Role toEntity(RoleUpdateDTO dto) {
        if (dto == null) {
            return null;
        }

        Role entity = new Role();
        entity.setId(dto.getId());
        entity.setName(dto.getName());
        entity.setDisplayName(dto.getDisplayName());
        entity.setDescription(dto.getDescription());

        return entity;
    }

    public static void copyToExistingEntity(
            RoleUpdateDTO dto,
            Role entity
    ) {
        if (dto == null || entity == null) {
            return;
        }

        entity.setName(dto.getName());
        entity.setDisplayName(dto.getDisplayName());
        entity.setDescription(dto.getDescription());
    }
}