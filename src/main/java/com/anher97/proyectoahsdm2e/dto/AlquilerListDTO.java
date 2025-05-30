package com.anher97.proyectoahsdm2e.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Data Transfer Object (DTO) para representar un alquiler en listas o vistas simplificadas.
 * <p>
 * Este DTO agrupa información relevante del alquiler junto con datos resumidos del usuario y camión asociados.
 * </p>
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AlquilerListDTO {

    /**
     * Identificador único del alquiler.
     */
    private int idAlquiler;

    /**
     * Apodo del usuario que realiza el alquiler.
     */
    private String apodo;

    /**
     * Nombre completo del usuario (combinación de nombre y apellido).
     */
    private String nombreCompleto;

    /**
     * Modelo del camión alquilado.
     */
    private String modeloCamion;

    /**
     * Marca del camión alquilado.
     */
    private String marcaCamion;

    /**
     * Fecha de inicio del período de alquiler.
     */
    private LocalDate fechaInicio;

    /**
     * Fecha de fin del período de alquiler.
     */
    private LocalDate fechaFin;

    /**
     * Estado actual del alquiler (ejemplo: PENDIENTE, CONFIRMADO, CANCELADO, FINALIZADO).
     */
    private String estado;
}
