package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.services;

import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.repositories.*;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos.*;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.entities.*;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.exceptions.*;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.mappers.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder = Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();

    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }
    @Override @Transactional(readOnly = true)
    public Page<UserDTO> list(Pageable pageable) {
        return userRepository.findAll(pageable).map(UserMapper::toDTO);
    }
    @Override @Transactional(readOnly = true)
    public UserUpdateDTO getForEdit(Long id) { return UserMapper.toUpdateDTO(requireUser(id)); }
    @Override @Transactional(readOnly = true)
    public UserDetailDTO getDetail(Long id) { return UserMapper.toDetailDTO(requireUser(id)); }
    @Override
    public void create(UserCreateDTO dto) {
        checkEmail(dto.getEmail(), null);
        if (dto.getLastPasswordChange() == null) dto.setLastPasswordChange(LocalDateTime.now().withNano(0));
        dto.setPasswordExpiresAt(dto.getLastPasswordChange().plusDays(90));
        User user = UserMapper.toEntity(dto, resolveRoles(dto.getRoleIds()));
        user.setPasswordHash(passwordEncoder.encode(dto.getPasswordHash()));
        userRepository.save(user);
    }
    @Override
    public void update(UserUpdateDTO dto) {
        User user = requireUser(dto.getId());
        checkEmail(dto.getEmail(), dto.getId());
        Set<Role> roles = resolveRoles(dto.getRoleIds());
        String password = dto.getPasswordHash();
        if (password != null && !password.isBlank()) {
            dto.setLastPasswordChange(LocalDateTime.now().withNano(0));
            if (!dto.isPasswordDatesValid()) throw new IllegalArgumentException("user.dates.order");
        }
        if (dto.getLastPasswordChange() == null) dto.setLastPasswordChange(LocalDateTime.now().withNano(0));
        dto.setPasswordExpiresAt(dto.getLastPasswordChange().plusDays(90));
        UserMapper.copyToExistingEntity(dto, user);
        if (password != null && !password.isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(password));
        }
        user.setRoles(roles);
        userRepository.save(user);
    }
    @Override
    public void delete(Long id) { requireUser(id); userRepository.deleteById(id); }
    private User requireUser(Long id) {
        User user = id == null ? null : userRepository.findById(id).orElse(null);
        if (user == null) throw new ResourceNotFoundException("user", "id", id);
        return user;
    }
    private void checkEmail(String email, Long id) {
        if ((id == null ? userRepository.existsByEmailIgnoreCase(email) : userRepository.existsByEmailIgnoreCaseAndIdNot(email, id))) throw new DuplicateResourceException("user", "email", email);
    }
    private Set<Role> resolveRoles(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) throw new ResourceNotFoundException("role", "roleIds", ids);
        Set<Role> roles = new HashSet<>(roleRepository.findAllById(ids));
        if (roles.size() != ids.size()) throw new ResourceNotFoundException("role", "roleIds", ids);
        return roles;
    }
}
