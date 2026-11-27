package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.HashSet;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserCreateDTO {

    private Long id;

    @NotBlank(message = "{user.email.required}")
    @Size(max = 100, message = "{user.email.size}")
    private String email;

    @NotBlank(message = "{user.password.required}")
    @Size(max = 500, message = "{user.password.size}")
    @ToString.Exclude
    private String passwordHash;

    private boolean active = true;
    private boolean accountNonLocked = true;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime lastPasswordChange;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime passwordExpiresAt;

    @NotNull(message = "{user.attempts.required}")
    @Min(value = 0, message = "{user.attempts.min}")
    private Integer failedLoginAttempts = 0;

    private boolean emailVerified;
    private boolean mustChangePassword;

    @NotEmpty(message = "{msg.user.roles.notempty}")
    private Set<@NotNull @Positive Long> roleIds = new HashSet<>();

    @AssertTrue(message = "{user.dates.order}")
    public boolean isPasswordDatesValid() {
        return lastPasswordChange == null
                || passwordExpiresAt == null
                || !passwordExpiresAt.isBefore(lastPasswordChange);
    }
}