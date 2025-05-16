package com.anher97.proyectoahsdm2e.dto;

import com.anher97.proyectoahsdm2e.entity.Alquiler;

public class CambioEstadoAlquilerDTO {

    private Alquiler.Estado nuevoEstado;

    public CambioEstadoAlquilerDTO() {}

    public CambioEstadoAlquilerDTO(Alquiler.Estado nuevoEstado) {
        this.nuevoEstado = nuevoEstado;
    }

    public Alquiler.Estado getNuevoEstado() {
        return nuevoEstado;
    }

    public void setNuevoEstado(Alquiler.Estado nuevoEstado) {
        this.nuevoEstado = nuevoEstado;
    }
}
