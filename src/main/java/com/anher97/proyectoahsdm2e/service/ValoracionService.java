package com.anher97.proyectoahsdm2e.service;

import com.anher97.proyectoahsdm2e.entity.Valoracion;

import java.util.List;

/**
 * Servicio encargado de gestionar las operaciones relacionadas con las valoraciones
 * realizadas por los usuarios sobre los camiones.
 */
public interface ValoracionService {

    /**
     * Crea una nueva valoración de un usuario sobre un camión.
     *
     * @param camionId   El ID del camión que se va a valorar.
     * @param usuarioId  El ID del usuario que realiza la valoración.
     * @param comentario El comentario del usuario sobre el camión.
     * @param puntuacion La puntuación otorgada al camión (por ejemplo, de 1 a 5).
     * @return La valoración creada.
     */
    Valoracion crearValoracion(int camionId, int usuarioId, String comentario, int puntuacion);

    /**
     * Obtiene todas las valoraciones realizadas sobre un camión específico.
     *
     * @param camionId El ID del camión del cual se desean obtener las valoraciones.
     * @return Una lista de valoraciones asociadas al camión.
     */
    List<Valoracion> obtenerValoracionesDeCamion(int camionId);

    /**
     * Obtiene todas las valoraciones realizadas por un usuario específico.
     *
     * @param usuarioId El ID del usuario del cual se desean obtener las valoraciones.
     * @return Una lista de valoraciones realizadas por el usuario.
     */
    List<Valoracion> obtenerValoracionesDeUsuario(int usuarioId);

    /**
     * Crea una nueva valoración utilizando los nombres identificativos en lugar de IDs.
     *
     * @param marca      La marca del camión.
     * @param modelo     El modelo del camión.
     * @param apodo      El apodo del usuario que realiza la valoración.
     * @param comentario El comentario del usuario.
     * @param puntuacion La puntuación otorgada al camión.
     * @return La valoración creada.
     */
    Valoracion crearValoracionPorNombre(String marca, String modelo, String apodo, String comentario, int puntuacion);
}
