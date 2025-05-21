package com.anher97.proyectoahsdm2e.dto;

import com.anher97.proyectoahsdm2e.entity.Alquiler;

public class CambioEstadoAlquilerDTO {

    private String nuevoEstado;

    public String getNuevoEstado() {
        return nuevoEstado;
    }

    public void setNuevoEstado(String nuevoEstado) {
        this.nuevoEstado = nuevoEstado;
    }
}
