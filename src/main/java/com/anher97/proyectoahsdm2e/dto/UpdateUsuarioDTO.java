package com.anher97.proyectoahsdm2e.dto;

import com.anher97.proyectoahsdm2e.entity.Usuario;
import com.anher97.proyectoahsdm2e.validator.ValidTelefono;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUsuarioDTO {
    @NotBlank(message = "{usuario.apodo.required}")
    private String apodo;

    @NotBlank(message = "{usuario.nombre.required}")
    private String nombre;

    @NotBlank(message = "{usuario.apellido.required}")
    private String apellido;

    @NotBlank(message = "{usuario.email.required}")
    @Email(message = "{usuario.email.invalid}")
    private String email;

    // Sin @NotBlank ni @StrongPassword para password, es opcional
    private String password;

    @NotBlank(message = "{usuario.phonenumber.required}")
    @ValidTelefono
    private String telefono;

    private Usuario.Rol rol;
}
