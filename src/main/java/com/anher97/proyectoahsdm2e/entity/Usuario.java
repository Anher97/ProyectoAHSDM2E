package com.anher97.proyectoahsdm2e.entity;

import com.anher97.proyectoahsdm2e.validator.UniqueApodo;
import com.anher97.proyectoahsdm2e.validator.UniqueEmail;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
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
    @UniqueApodo
    @Column(name = "apodo", nullable = false)
    private String apodo;

    @NotBlank
    @Column(name = "nombre", nullable = false)
    private String nombre;

    @NotBlank
    @Column(name = "apellido", nullable = false)
    private String apellido;

    @UniqueEmail
    @Email
    @NotBlank
    @Column(name = "email", nullable = false)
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
    public Usuario(String apodo, String nombre, String apellido, String email, String password, Rol rol) {
        this.apodo = apodo;
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        this.password = password;
        this.rol = rol;
    }

    // Enum para los roles
    public enum Rol {
        EMPLEADO, CLIENTE, ADMINISTRADOR
    }
}
