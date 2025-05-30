package com.anher97.proyectoahsdm2e.entity;

import com.anher97.proyectoahsdm2e.validator.ValidTelefono;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Representa un usuario registrado en el sistema.
 * <p>
 * La entidad contiene información personal, datos de acceso y rol del usuario.
 * </p>
 * <p>
 * Se usa validación para campos como teléfono y email.
 * </p>
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "usuarios")
public class Usuario {

    /**
     * Identificador único del usuario.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private int idUsuario;

    /**
     * Apodo del usuario. Campo case sensitive para distinción de mayúsculas y minúsculas.
     */
    @NotBlank
    @Column(name = "apodo", nullable = false, columnDefinition = "varchar(255) binary")
    private String apodo;

    /**
     * Nombre real del usuario.
     */
    @NotBlank
    @Column(name = "nombre", nullable = false)
    private String nombre;

    /**
     * Apellido del usuario.
     */
    @NotBlank
    @Column(name = "apellido", nullable = false)
    private String apellido;

    /**
     * Número de teléfono del usuario, validado con una anotación personalizada {@link ValidTelefono}.
     */
    @ValidTelefono
    private String telefono;

    /**
     * Correo electrónico del usuario. Campo case sensitive.
     */
    @Email
    @NotBlank
    @Column(name = "email", nullable = false, columnDefinition = "varchar(255) binary")
    private String email;

    /**
     * Contraseña del usuario, almacenada cifrada.
     */
    @NotBlank
    @Column(name = "password", nullable = false)
    private String password;

    /**
     * Rol del usuario en el sistema.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "rol", nullable = false)
    private Rol rol;

    /**
     * Indica si el usuario ha sido borrado lógicamente.
     */
    @Column(name = "borrado", nullable = false)
    private boolean borrado = false;

    /**
     * Constructor para crear un usuario con los campos esenciales,
     * sin incluir el idUsuario que se genera automáticamente.
     *
     * @param apodo    Apodo del usuario.
     * @param nombre   Nombre del usuario.
     * @param apellido Apellido del usuario.
     * @param email    Correo electrónico.
     * @param password Contraseña cifrada.
     * @param telefono Teléfono del usuario.
     * @param rol      Rol asignado.
     */
    public Usuario(String apodo, String nombre, String apellido, String email, String password, String telefono, Rol rol) {
        this.apodo = apodo;
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        this.password = password;
        this.telefono = telefono;
        this.rol = rol;
    }

    /**
     * Enum que define los roles posibles para un usuario.
     */
    public enum Rol {
        EMPLEADO, CLIENTE, ADMINISTRADOR
    }
}
