package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.services;

import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.repositories.RoleRepository;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.repositories.UserRepository;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.*;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.entities.Role;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.exceptions.*;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.mappers.RoleMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.List;

@Service
@Transactional
public class RoleServiceImpl implements RoleService {
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;

    public RoleServiceImpl(RoleRepository roleRepository, UserRepository userRepository) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
    }
    @Override @Transactional(readOnly = true)
    public Page<RoleDTO> list(Pageable pageable) {
        return roleRepository.findAll(pageable).map(RoleMapper::toDTO);
    }
    @Override @Transactional(readOnly = true)
    public List<RoleDTO> listAll() { return RoleMapper.toDTOList(roleRepository.findAll(Sort.by("name"))); }
    @Override @Transactional(readOnly = true)
    public RoleUpdateDTO getForEdit(Long id) { return RoleMapper.toUpdateDTO(requireRole(id)); }
    @Override @Transactional(readOnly = true)
    public RoleDetailDTO getDetail(Long id) { return RoleMapper.toDetailDTO(requireRole(id)); }
    @Override
    public void create(RoleCreateDTO dto) {
        checkName(dto.getName(), null);
        roleRepository.save(RoleMapper.toEntity(dto));
    }
    @Override
    public void update(RoleUpdateDTO dto) {
        Role role = requireRole(dto.getId());
        checkName(dto.getName(), dto.getId());
        RoleMapper.copyToExistingEntity(dto, role);
        roleRepository.save(role);
    }
    @Override
    public void delete(Long id) {
        requireRole(id);
        if (userRepository.existsByRoles_Id(id)) throw new DataIntegrityViolationException("Rol asignado a usuarios");
        roleRepository.deleteById(id);
    }
    private Role requireRole(Long id) {
        Role role = id == null ? null : roleRepository.findById(id).orElse(null);
        if (role == null) throw new ResourceNotFoundException("role", "id", id);
        return role;
    }
    private void checkName(String name, Long id) {
        if ((id == null ? roleRepository.existsByNameIgnoreCase(name) : roleRepository.existsByNameIgnoreCaseAndIdNot(name, id))) throw new DuplicateResourceException("role", "name", name);
    }
}
