package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PasswordResetRequestDTO {

    @NotBlank
    @Email
    private String email;
}