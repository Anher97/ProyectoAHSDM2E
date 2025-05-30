package com.anher97.proyectoahsdm2e.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * Data Transfer Object (DTO) utilizado para cambiar el estado de un alquiler.
 * <p>
 * Este DTO contiene únicamente el nuevo estado que se desea asignar a un alquiler.
 * </p>
 * <p>
 * La propiedad {@code nuevoEstado} debe coincidir con uno de los estados definidos en
 * la enumeración {@link com.anher97.proyectoahsdm2e.entity.Alquiler.Estado}.
 * </p>
 */
@Getter
@Setter
public class CambioEstadoAlquilerDTO {

    /**
     * Nuevo estado que se desea asignar al alquiler.
     */
    private String nuevoEstado;


}
