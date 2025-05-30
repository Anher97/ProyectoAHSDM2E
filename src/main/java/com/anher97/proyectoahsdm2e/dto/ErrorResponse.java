package com.anher97.proyectoahsdm2e.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO para representar una respuesta de error.
 * <p>
 * Este objeto se utiliza para encapsular un mensaje de error que puede ser
 * enviado como respuesta desde el backend cuando ocurre alguna excepción o
 * situación inesperada.
 * </p>
 */
@Getter
@Setter
public class ErrorResponse {

    /**
     * Mensaje descriptivo del error.
     */
    private String message;

    /**
     * Constructor que inicializa el mensaje de error.
     *
     * @param message Mensaje descriptivo del error.
     */
    public ErrorResponse(String message) {
        this.message = message;
    }
}
