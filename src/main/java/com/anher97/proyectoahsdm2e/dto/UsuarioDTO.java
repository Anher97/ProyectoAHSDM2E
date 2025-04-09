package com.anher97.proyectoahsdm2e.dto;

import com.anher97.proyectoahsdm2e.entity.Usuario.Rol;
import com.anher97.proyectoahsdm2e.validator.UniqueApodo;
import com.anher97.proyectoahsdm2e.validator.UniqueEmail;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UsuarioDTO {

    @NotBlank
    @UniqueApodo
    private String apodo;

    @NotBlank
    private String nombre;

    @NotBlank
    private String apellido;

    @Email
    @NotBlank
    @UniqueEmail
    private String email;

    @NotBlank
    private String password;

    private Rol rol;
}
