package com.anher97.proyectoahsdm2e.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AlquilerListDTO {

    private int idAlquiler;

    // Usuario
    private String apodo;
    private String nombreCompleto;

    // Camión
    private String modeloCamion;
    private String marcaCamion;

    // Fechas
    private LocalDate fechaInicio;
    private LocalDate fechaFin;

    private String estado;
}