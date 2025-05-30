package com.anher97.proyectoahsdm2e.dto;

import com.anher97.proyectoahsdm2e.entity.Usuario.Rol;
import com.anher97.proyectoahsdm2e.validator.StrongPassword;
import com.anher97.proyectoahsdm2e.validator.ValidTelefono;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO para la creación de un nuevo usuario.
 * <p>
 * Este objeto se utiliza para recibir los datos necesarios para registrar un usuario en la aplicación.
 * Incluye validaciones para asegurar que los datos cumplan con los requisitos mínimos.
 * </p>
 * <p>
 * Las validaciones incluidas son:
 * <ul>
 *     <li>{@code @NotBlank} para campos obligatorios.</li>
 *     <li>{@code @Email} para validar formato de correo electrónico.</li>
 *     <li>{@link StrongPassword} para asegurar la fortaleza de la contraseña.</li>
 *     <li>{@link ValidTelefono} para validar el formato del teléfono.</li>
 * </ul>
 * </p>
 * <p>
 * El campo {@code rol} indica el rol que tendrá el usuario, basado en la enumeración
 * {@link Rol}.
 * </p>
 */
@Getter
@Setter
public class CrearUsuarioDTO {

    /**
     * Apodo del usuario.
     */
    @NotBlank(message = "{usuario.apodo.required}")
    private String apodo;

    /**
     * Nombre del usuario.
     */
    @NotBlank(message = "{usuario.nombre.required}")
    private String nombre;

    /**
     * Apellido del usuario.
     */
    @NotBlank(message = "{usuario.apellido.required}")
    private String apellido;

    /**
     * Email del usuario.
     */
    @NotBlank(message = "{usuario.email.required}")
    @Email(message = "{usuario.email.invalid}")
    private String email;

    /**
     * Contraseña del usuario.
     */
    @NotBlank(message = "{usuario.password.required}")
    @StrongPassword
    private String password;

    /**
     * Teléfono del usuario.
     */
    @NotBlank(message = "{usuario.phonenumber.required}")
    @ValidTelefono
    private String telefono;

    /**
     * Rol del usuario.
     */
    private Rol rol;

    /**
     * Establece el teléfono del usuario.
     * Se incluye un println para debugging del valor recibido.
     *
     * @param telefono teléfono a establecer
     */
    public void setTelefono(String telefono) {
        System.out.println("DTO::Telefono recibido: " + telefono);
        this.telefono = telefono;
    }
}
