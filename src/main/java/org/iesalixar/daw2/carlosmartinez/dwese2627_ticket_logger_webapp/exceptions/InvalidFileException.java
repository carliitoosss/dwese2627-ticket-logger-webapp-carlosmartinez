package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.exceptions;

import lombok.Getter;

/** Excepción de dominio reutilizable por la capa de servicios (UD04-6). */
@Getter
public class InvalidFileException extends RuntimeException {
    private final String resource;
    private final String field;
    private final Object value;

    public InvalidFileException(String resource, String field, Object value) {
        super("Invalid file: " + resource + " (" + field + "=" + value + ")");
        this.resource = resource;
        this.field = field;
        this.value = value;
    }

    public InvalidFileException(String resource, String field, Object value, String detail) {
        super("Invalid file for " + resource + " (" + field + "=" + value + "): " + detail);
        this.resource = resource;
        this.field = field;
        this.value = value;
    }
}
