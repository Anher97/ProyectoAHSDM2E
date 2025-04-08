package com.anher97.proyectoahsdm2e.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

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

    @Column(name = "apodo", nullable = false)
    private String apodo;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "apellido", nullable = false)
    private String apellido;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "password", nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "rol", nullable = false)
    private Rol rol;

    // Relación OneToMany con Alquiler
    @OneToMany(mappedBy = "usuario")
    @JsonIgnore
    private List<Alquiler> alquileres;

    @OneToMany(mappedBy = "usuario")
    @JsonIgnore
    private List<Valoracion> valoraciones;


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
        ROLE_EMPLEADO, ROLE_CLIENTE, ROLE_ADMINISTRADOR
    }
}
