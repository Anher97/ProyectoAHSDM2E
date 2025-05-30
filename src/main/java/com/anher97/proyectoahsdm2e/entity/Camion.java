package com.anher97.proyectoahsdm2e.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;



/**
 * Representa un camión disponible para alquiler.
 * <p>
 * La entidad contiene información sobre la marca, modelo, año,
 * precio por día, disponibilidad, descripción, imagen, y estado lógico de borrado.
 * </p>
 * <p>
 * La combinación de marca y modelo debe ser única en la base de datos.
 * </p>
 */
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

    /**
     * Identificador único del camión.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_camion")
    private int idCamion;

    /**
     * Marca del camión (por ejemplo, Ford, Volvo).
     */
    @Column(name = "marca", nullable = false)
    private String marca;

    /**
     * Modelo del camión (por ejemplo, F-150, FH16).
     */
    @Column(name = "modelo", nullable = false)
    private String modelo;

    /**
     * Año de fabricación del camión.
     */
    @Column(name = "anio", nullable = false)
    private int anio;

    /**
     * Precio de alquiler por día del camión.
     */
    @Column(name = "precio_por_dia", nullable = false)
    private double precioPorDia;

    /**
     * Indica si el camión está disponible para alquiler.
     */
    @Column(name = "disponibilidad", nullable = false)
    private boolean disponibilidad;

    /**
     * Descripción adicional del camión.
     */
    @Column(name = "descripcion")
    private String descripcion;

    /**
     * Marca si el camión ha sido borrado lógicamente.
     */
    @Column(name = "borrado", nullable = false)
    private boolean borrado = false;

    /**
     * Ruta o URL de la imagen del camión.
     */
    @Column(name = "imagen")
    private String imagen;

    /**
     * Constructor para crear un camión con los datos esenciales,
     * excepto el id y el flag de borrado.
     *
     * @param marca          Marca del camión.
     * @param modelo         Modelo del camión.
     * @param anio           Año de fabricación.
     * @param precioPorDia   Precio por día de alquiler.
     * @param disponibilidad Disponibilidad para alquiler.
     * @param descripcion    Descripción del camión.
     * @param imagen         Ruta o URL de la imagen.
     */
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
