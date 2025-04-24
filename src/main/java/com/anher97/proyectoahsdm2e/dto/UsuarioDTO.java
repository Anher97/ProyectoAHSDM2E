package com.anher97.proyectoahsdm2e.dto;

import com.anher97.proyectoahsdm2e.entity.Usuario.Rol;
import com.anher97.proyectoahsdm2e.validator.StrongPassword;
import com.anher97.proyectoahsdm2e.validator.UniqueApodo;
import com.anher97.proyectoahsdm2e.validator.UniqueEmail;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UsuarioDTO {

    @NotBlank(message = "{usuario.apodo.required}")
    @UniqueApodo
    private String apodo;

    @NotBlank(message = "{usuario.nombre.required}")
    private String nombre;

    @NotBlank(message = "{usuario.apellido.required}")
    private String apellido;

    @NotBlank(message = "{usuario.email.required}")
    @Email(message = "{usuario.email.invalid}")
    @UniqueEmail
    private String email;

    @NotBlank(message = "{usuario.password.required}")
    @StrongPassword
    private String password;

    private Rol rol;
}
