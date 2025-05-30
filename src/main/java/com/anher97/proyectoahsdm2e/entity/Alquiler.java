package com.anher97.proyectoahsdm2e.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Representa un alquiler de un camión realizado por un usuario.
 * <p>
 * Esta entidad contiene información sobre el usuario que realiza el alquiler,
 * el camión alquilado, las fechas de inicio y fin del alquiler,
 * el costo total, y el estado actual del alquiler.
 * </p>
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "alquileres")
public class Alquiler {

    /**
     * Identificador único del alquiler.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_alquiler")
    private int idAlquiler;

    /**
     * Usuario que realiza el alquiler.
     */
    @ManyToOne
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    /**
     * Camión que es alquilado.
     */
    @ManyToOne
    @JoinColumn(name = "id_camion")
    private Camion camion;

    /**
     * Fecha de inicio del alquiler.
     */
    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    /**
     * Fecha de finalización del alquiler.
     */
    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    /**
     * Costo total del alquiler.
     */
    @Column(name = "total", nullable = false)
    private double total;

    /**
     * Estado actual del alquiler.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private Estado estado;

    /**
     * Enum que define los posibles estados de un alquiler.
     */
    public enum Estado {
        PENDIENTE, CONFIRMADO, CANCELADO, FINALIZADO
    }

    /**
     * Constructor que inicializa un alquiler con todos los parámetros excepto el id.
     *
     * @param usuario     Usuario que realiza el alquiler.
     * @param camion      Camión que se alquila.
     * @param fechaInicio Fecha de inicio del alquiler.
     * @param fechaFin    Fecha de fin del alquiler.
     * @param total       Costo total del alquiler.
     * @param estado      Estado del alquiler.
     */
    public Alquiler(Usuario usuario, Camion camion, LocalDate fechaInicio, LocalDate fechaFin, double total, Estado estado) {
        this.usuario = usuario;
        this.camion = camion;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.total = total;
        this.estado = estado;
    }
}
