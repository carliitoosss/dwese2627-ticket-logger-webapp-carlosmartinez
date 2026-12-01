package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.repositories;

import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.entities.Role;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.repositories.UserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public DatabaseUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        var account = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        String[] authorities = account.getRoles().stream()
                .map(Role::getName)
                .toArray(String[]::new);

        return User.withUsername(account.getEmail())
                .password(account.getPasswordHash())
                .authorities(authorities)
                .disabled(!account.isActive())
                .accountLocked(!account.isAccountNonLocked())
                .build();
    }
}