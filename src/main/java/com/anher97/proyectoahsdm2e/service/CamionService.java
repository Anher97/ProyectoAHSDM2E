package com.anher97.proyectoahsdm2e.service;

import com.anher97.proyectoahsdm2e.entity.Camion;
import com.anher97.proyectoahsdm2e.repository.CamionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Servicio encargado de gestionar las operaciones relacionadas con los camiones.
 * Este servicio permite obtener, guardar, eliminar y listar camiones.
 */
@Service
public class CamionService {

    private final CamionRepository camionRepository;

    /**
     * Constructor que inyecta el repositorio de camiones necesario para el servicio.
     *
     * @param camionRepository El repositorio de camiones.
     */
    @Autowired
    public CamionService(CamionRepository camionRepository) {
        this.camionRepository = camionRepository;
    }

    /**
     * Obtiene un camión por su ID.
     * Si el camión no se encuentra, retorna null.
     *
     * @param id El ID del camión.
     * @return El camión con el ID proporcionado, o null si no se encuentra.
     */
    public Camion getCamionById(int id) {
        return camionRepository.findById(id).orElse(null);
    }

    /**
     * Guarda un nuevo camión en el repositorio o actualiza uno existente.
     *
     * @param camion El camión a guardar o actualizar.
     * @return El camión guardado o actualizado.
     */
    public Camion saveCamion(Camion camion) {
        return camionRepository.save(camion);
    }

    /**
     * Elimina un camión del repositorio por su ID.
     *
     * @param id El ID del camión a eliminar.
     */
    public void deleteCamion(int id) {
        camionRepository.deleteById(id);
    }

    /**
     * Obtiene una lista de todos los camiones registrados en el repositorio.
     *
     * @return Una lista iterable de todos los camiones.
     */
    public Iterable<Camion> getAllCamiones() {
        return camionRepository.findAll();
    }
}
