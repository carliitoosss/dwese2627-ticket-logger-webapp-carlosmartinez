package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.exceptions;

import lombok.Getter;

/** Excepción de dominio reutilizable por la capa de servicios (UD04-6). */
@Getter
public class ResourceNotFoundException extends RuntimeException {
    private final String resource;
    private final String field;
    private final Object value;

    public ResourceNotFoundException(String resource, String field, Object value) {
        super("Resource not found: " + resource + " (" + field + "=" + value + ")");
        this.resource = resource;
        this.field = field;
        this.value = value;
    }
}
