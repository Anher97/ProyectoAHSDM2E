package com.anher97.proyectoahsdm2e.service;

import com.anher97.proyectoahsdm2e.dto.AlquilerListDTO;
import com.anher97.proyectoahsdm2e.entity.Alquiler;

import java.time.LocalDate;
import java.util.List;

/**
 * Interfaz para la gestión de alquileres.
 * <p>
 * Define las operaciones básicas para realizar, obtener, modificar y listar alquileres
 * relacionados con usuarios y camiones.
 * </p>
 */
public interface AlquilerService {

    /**
     * Realiza un nuevo alquiler de un camión para un usuario en un rango de fechas determinado.
     *
     * @param usuarioId   Identificador del usuario que realiza el alquiler.
     * @param camionId    Identificador del camión a alquilar.
     * @param fechaInicio Fecha de inicio del alquiler.
     * @param fechaFin    Fecha de fin del alquiler.
     * @return El objeto {@link Alquiler} que representa el alquiler realizado.
     */
    Alquiler realizarAlquiler(int usuarioId, int camionId, LocalDate fechaInicio, LocalDate fechaFin);

    /**
     * Obtiene un alquiler por su identificador.
     *
     * @param alquilerId Identificador del alquiler.
     * @return El objeto {@link Alquiler} correspondiente al identificador dado.
     */
    Alquiler obtenerAlquiler(int alquilerId);

    /**
     * Cambia el estado de un alquiler existente.
     *
     * @param alquilerId  Identificador del alquiler cuyo estado se desea cambiar.
     * @param nuevoEstado Nuevo estado que se asignará al alquiler.
     */
    void cambiarEstadoAlquiler(int alquilerId, String nuevoEstado);

    /**
     * Obtiene la lista de alquileres asociados a un camión específico.
     *
     * @param camionId Identificador del camión.
     * @return Lista de {@link Alquiler} asociados al camión indicado.
     */
    List<Alquiler> obtenerAlquileresPorCamion(int camionId);

    /**
     * Obtiene la lista de alquileres realizados por un usuario específico.
     *
     * @param usuarioId Identificador del usuario.
     * @return Lista de {@link Alquiler} realizados por el usuario indicado.
     */
    List<Alquiler> obtenerAlquileresPorUsuario(int usuarioId);

    /**
     * Lista todos los alquileres disponibles en forma de DTOs para su visualización.
     *
     * @return Lista de objetos {@link AlquilerListDTO} que representan los alquileres.
     */
    List<AlquilerListDTO> listarAlquileres();
}
