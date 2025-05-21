package com.anher97.proyectoahsdm2e.entity;

import com.anher97.proyectoahsdm2e.validator.UniqueApodo;
import com.anher97.proyectoahsdm2e.validator.UniqueEmail;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private int idUsuario;

    @NotBlank
    @Column(name = "apodo", nullable = false, columnDefinition = "varchar(255) binary") // Para que sea case sensitive
    private String apodo;

    @NotBlank
    @Column(name = "nombre", nullable = false)
    private String nombre;

    @NotBlank
    @Column(name = "apellido", nullable = false)
    private String apellido;

    @NotBlank
    @Column(name = "telefono", nullable = false)
    @Pattern(
            regexp = "^[0-9]{7,15}$",
            message = "Formato de teléfono inválido"
    )
    private String telefono;

    @Email
    @NotBlank
    @Column(name = "email", nullable = false, columnDefinition = "varchar(255) binary") // Para que sea case sensitive
    private String email;

    @NotBlank
    @Column(name = "password", nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "rol", nullable = false)
    private Rol rol;

    @Column(name = "borrado", nullable = false)
    private boolean borrado = false;


    // Constructor sin idUsuario
    public Usuario(String apodo, String nombre, String apellido, String email, String password, String telefono, Rol rol) {
        this.apodo = apodo;
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        this.password = password;
        this.telefono = telefono.replaceAll("\\s+", ""); // Elimina todos los espacios
        this.rol = rol;
    }

    // Enum para los roles
    public enum Rol {
        EMPLEADO, CLIENTE, ADMINISTRADOR
    }
}
