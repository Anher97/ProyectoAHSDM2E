package com.anher97.proyectoahsdm2e.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO para la solicitud de login.
 * <p>
 * Contiene los datos necesarios para que un usuario inicie sesión en la aplicación.
 * </p>
 */
@Getter
@Setter
public class LoginRequest {

    /**
     * Nombre de usuario para autenticación.
     */
    @Schema(description = "Nombre de usuario", example = "Admin", defaultValue = "Admin")
    private String username;

    /**
     * Contraseña asociada al usuario.
     */
    @Schema(description = "Contraseña", example = "12345", defaultValue = "12345")
    private String password;
}
