package com.anher97.proyectoahsdm2e.service;

import com.anher97.proyectoahsdm2e.dto.AlquilerListDTO;
import com.anher97.proyectoahsdm2e.entity.Alquiler;

import java.time.LocalDate;
import java.util.List;

public interface AlquilerService {
    Alquiler realizarAlquiler(int usuarioId, int camionId, LocalDate fechaInicio, LocalDate fechaFin);
    Alquiler obtenerAlquiler(int alquilerId);
    Alquiler cambiarEstado(int alquilerId, Alquiler.Estado nuevoEstado);
    List<Alquiler> obtenerAlquileresPorCamion(int camionId);
    List<Alquiler> obtenerAlquileresPorUsuario(int usuarioId);
    List<AlquilerListDTO> listarAlquileres();
    void cambiarEstadoAlquiler(int idAlquiler, Alquiler.Estado nuevoEstado);

}
