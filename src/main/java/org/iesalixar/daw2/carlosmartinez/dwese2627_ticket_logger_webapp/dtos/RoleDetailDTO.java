package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.dtos;

import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleDetailDTO {

    private Long id;
    private String name;

    @NotBlank(message = "{role.displayName.required}")
    @Size(max = 100, message = "{role.displayName.size}")
    private String displayName;
    @Size(max = 255, message = "{role.description.size}")
    private String description;
}
