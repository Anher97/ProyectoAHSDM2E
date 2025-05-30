package com.anher97.proyectoahsdm2e.service;

import com.anher97.proyectoahsdm2e.entity.Camion;

/**
 * Interfaz que define las operaciones básicas para gestionar camiones,
 * incluyendo obtener, guardar, eliminar, listar y actualizar disponibilidad.
 */
public interface CamionService {

    /**
     * Obtiene un camión por su ID.
     *
     * @param id ID del camión a buscar.
     * @return El camión correspondiente al ID proporcionado.
     */
    Camion getCamionById(int id);

    /**
     * Guarda un camión en la base de datos.
     *
     * @param camion Objeto Camion a guardar.
     * @return El camión guardado con su ID asignado.
     */
    Camion saveCamion(Camion camion);

    /**
     * Elimina un camión por su ID.
     *
     * @param id ID del camión a eliminar.
     * @return Mensaje que indica el resultado de la operación.
     */
    String deleteCamion(int id);

    /**
     * Obtiene todos los camiones disponibles.
     *
     * @return Un iterable con todos los camiones.
     */
    Iterable<Camion> getAllCamiones();

    /**
     * Obtiene un camión dado su marca y modelo.
     *
     * @param marca  Marca del camión.
     * @param modelo Modelo del camión.
     * @return El camión que coincide con la marca y modelo indicados.
     */
    Camion getCamionByMarcaYModelo(String marca, String modelo);

    /**
     * Actualiza la disponibilidad de un camión específico.
     *
     * @param idCamion       ID del camión a actualizar.
     * @param disponibilidad Nuevo estado de disponibilidad.
     */
    void actualizarDisponibilidadCamion(int idCamion, boolean disponibilidad);
}
