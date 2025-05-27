package com.anher97.proyectoahsdm2e.service;

import com.anher97.proyectoahsdm2e.entity.Valoracion;

import java.util.List;

public interface ValoracionService {
    Valoracion crearValoracion(int camionId, int usuarioId, String comentario, int puntuacion);
    List<Valoracion> obtenerValoracionesDeCamion(int camionId);
    List<Valoracion> obtenerValoracionesDeUsuario(int usuarioId);
    Valoracion crearValoracionPorNombre(String marca, String modelo, String apodo, String comentario, int puntuacion);

}
