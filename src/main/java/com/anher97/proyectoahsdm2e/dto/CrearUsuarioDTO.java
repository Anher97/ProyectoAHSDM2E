package com.anher97.proyectoahsdm2e.dto;

import com.anher97.proyectoahsdm2e.entity.Usuario.Rol;
import com.anher97.proyectoahsdm2e.validator.StrongPassword;
import com.anher97.proyectoahsdm2e.validator.ValidTelefono;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CrearUsuarioDTO {

    @NotBlank(message = "{usuario.apodo.required}")
    private String apodo;

    @NotBlank(message = "{usuario.nombre.required}")
    private String nombre;

    @NotBlank(message = "{usuario.apellido.required}")
    private String apellido;

    @NotBlank(message = "{usuario.email.required}")
    @Email(message = "{usuario.email.invalid}")
    private String email;

    @NotBlank(message = "{usuario.password.required}")
    @StrongPassword
    private String password;

    @NotBlank(message = "{usuario.phonenumber.required}")
    @ValidTelefono
    private String telefono;

    private Rol rol;

    public void setTelefono(String telefono) {
        System.out.println("DTO::Telefono recibido: " + telefono);
        this.telefono = telefono;
    }

}
