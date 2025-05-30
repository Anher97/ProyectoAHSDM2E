package com.anher97.proyectoahsdm2e.dto;

import com.anher97.proyectoahsdm2e.entity.Usuario;
import com.anher97.proyectoahsdm2e.validator.ValidTelefono;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO para actualizar los datos de un usuario.
 * <p>
 * Contiene los campos que pueden ser modificados en un usuario existente.
 * La contraseña es opcional en esta actualización.
 * </p>
 */
@Getter
@Setter
public class UpdateUsuarioDTO {

    /**
     * Apodo del usuario. Campo obligatorio.
     */
    @NotBlank(message = "{usuario.apodo.required}")
    private String apodo;

    /**
     * Nombre del usuario. Campo obligatorio.
     */
    @NotBlank(message = "{usuario.nombre.required}")
    private String nombre;

    /**
     * Apellido del usuario. Campo obligatorio.
     */
    @NotBlank(message = "{usuario.apellido.required}")
    private String apellido;

    /**
     * Correo electrónico del usuario. Campo obligatorio y debe tener formato válido.
     */
    @NotBlank(message = "{usuario.email.required}")
    @Email(message = "{usuario.email.invalid}")
    private String email;

    /**
     * Contraseña del usuario. Campo opcional en la actualización.
     */
    private String password;

    /**
     * Teléfono del usuario. Campo obligatorio y debe cumplir con la validación personalizada.
     */
    @NotBlank(message = "{usuario.phonenumber.required}")
    @ValidTelefono
    private String telefono;

    /**
     * Rol asignado al usuario.
     */
    private Usuario.Rol rol;
}
