package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.config;

import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.entities.Role;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth
                        .requestMatchers("/users", "/users/**", "/roles", "/roles/**").hasRole("ADMIN")
                        .requestMatchers("/profile", "/profile/**", "/uploads/**").authenticated()
                        .requestMatchers("/regions/new", "/regions/edit", "/provinces/new", "/provinces/edit")
                        .hasAnyRole("ADMIN", "MANAGER")
                        .requestMatchers(HttpMethod.POST, "/regions/**", "/provinces/**").hasAnyRole("ADMIN", "MANAGER")
                        .anyRequest().permitAll())
                .formLogin(login -> login.defaultSuccessUrl("/"))
                .logout(logout -> logout.logoutSuccessUrl("/"))
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    }

    @Bean
    UserDetailsService userDetailsService(UserRepository users) {
        return email -> users.findByEmailIgnoreCase(email)
                .filter(user -> !user.getPasswordHash().equals("!"))
                .map(user -> new Account(user.getId(), user.getEmail(), user.getPasswordHash(),
                        user.isActive(), user.isAccountNonLocked(),
                        user.getRoles().stream().map(Role::getName).toArray(String[]::new)))
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }

    @Bean
    ApplicationRunner initialAdmin(UserRepository users, PasswordEncoder encoder,
            @Value("${app.initial-admin-password}") String password) {
        return args -> {
            if (password.isBlank()) return;
            if (password.length() < 12) {
                throw new IllegalArgumentException("APP_INITIAL_ADMIN_PASSWORD debe tener al menos 12 caracteres");
            }
            users.findByEmailIgnoreCase("admin@app.local")
                    .filter(user -> user.getPasswordHash().equals("!"))
                    .ifPresent(user -> {
                        user.setPasswordHash(encoder.encode(password));
                        users.save(user);
                    });
        };
    }

    public static final class Account extends User {
        private final Long id;

        Account(Long id, String email, String password, boolean enabled, boolean unlocked, String[] authorities) {
            super(email, password, enabled, true, true, unlocked,
                    org.springframework.security.core.authority.AuthorityUtils.createAuthorityList(authorities));
            this.id = id;
        }

        public Long getId() {
            return id;
        }
    }
}
