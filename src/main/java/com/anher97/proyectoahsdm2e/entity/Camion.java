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
@Table(
        name = "camiones",
        uniqueConstraints = @UniqueConstraint(columnNames = {"marca", "modelo"})
)

public class Camion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_camion")
    private int idCamion;

    @Column(name = "marca", nullable = false)
    private String marca;

    @Column(name = "modelo", nullable = false)
    private String modelo;

    @Column(name = "anio", nullable = false)
    private int anio;

    @Column(name = "precio_por_dia", nullable = false)
    private double precioPorDia;

    @Column(name = "disponibilidad", nullable = false)
    private boolean disponibilidad;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "borrado", nullable = false)
    private boolean borrado = false;

    @Column(name = "imagen")
    private String imagen;

    public Camion(String marca, String modelo, int anio, double precioPorDia, boolean disponibilidad, String descripcion, String imagen) {
        this.marca = marca;
        this.modelo = modelo;
        this.anio = anio;
        this.precioPorDia = precioPorDia;
        this.disponibilidad = disponibilidad;
        this.descripcion = descripcion;
        this.imagen = imagen;
    }
}
