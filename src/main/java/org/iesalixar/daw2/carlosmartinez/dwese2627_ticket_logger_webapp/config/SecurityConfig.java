package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.handlers.CustomOAuth2FailureHandler;
import org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.services.GitHubOAuth2UserService;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, GitHubOAuth2UserService gitHubOAuth2UserService,
            CustomOAuth2FailureHandler customOAuth2FailureHandler) throws Exception {
        return http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/hello", "/css/**", "/js/**", "/images/**")
                        .permitAll()
                        .requestMatchers("/auth/forgot-password", "/auth/forgot", "/auth/reset-password")
                        .permitAll()
                        .requestMatchers("/users", "/users/**", "/roles", "/roles/**")
                        .hasRole("ADMIN")
                        .requestMatchers("/regions", "/regions/**")
                        .hasAnyRole("ADMIN", "MANAGER")
                        .requestMatchers("/provinces", "/provinces/**")
                        .hasRole("MANAGER")
                        .requestMatchers("/profile", "/profile/**", "/uploads/**")
                        .hasRole("USER")
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll())
                .oauth2Login(oauth2 -> oauth2
                        .loginPage("/login")
                        .userInfoEndpoint(userInfo -> userInfo.userService(gitHubOAuth2UserService))
                        .failureHandler(customOAuth2FailureHandler)
                        .defaultSuccessUrl("/", true)
                        .permitAll())
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}