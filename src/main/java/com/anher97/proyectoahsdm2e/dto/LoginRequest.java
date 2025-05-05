package com.anher97.proyectoahsdm2e.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {
    @Schema(description = "Nombre de usuario", example = "Admin", defaultValue = "Admin")
    private String username;

    @Schema(description = "Contraseña", example = "12345", defaultValue = "12345")
    private String password;
}
