package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleUpdateDTO {

    @NotNull
    @Positive
    private Long id;

    @NotBlank(message = "{role.name.required}")
    @Size(max = 50, message = "{role.name.size}")
    private String name;

    @NotBlank(message = "{role.displayName.required}")
    @Size(max = 100, message = "{role.displayName.size}")
    private String displayName;
    @Size(max = 255, message = "{role.description.size}")
    private String description;
}
