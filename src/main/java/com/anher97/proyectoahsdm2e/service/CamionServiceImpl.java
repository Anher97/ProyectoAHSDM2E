package com.anher97.proyectoahsdm2e.service;

import com.anher97.proyectoahsdm2e.entity.Camion;
import com.anher97.proyectoahsdm2e.exception.RegistroBorradoException;
import com.anher97.proyectoahsdm2e.repository.CamionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Servicio encargado de gestionar las operaciones relacionadas con los camiones.
 * Este servicio permite obtener, guardar, eliminar y listar camiones,
 * así como actualizar su disponibilidad.
 */
@Service
public class CamionServiceImpl implements CamionService {

    private static final Logger logger = LoggerFactory.getLogger(CamionServiceImpl.class);

    private final CamionRepository camionRepository;

    /**
     * Constructor que inyecta el repositorio de camiones necesario para el servicio.
     *
     * @param camionRepository El repositorio de camiones.
     */
    @Autowired
    public CamionServiceImpl(CamionRepository camionRepository) {
        this.camionRepository = camionRepository;
    }

    /**
     * Obtiene un camión por su ID.
     * Si el camión no se encuentra, retorna null.
     * <p>
     * Si el camión se encuentra y ha sido borrado, se lanza una excepción {@link RegistroBorradoException}.
     * </p>
     *
     * @param id El ID del camión.
     * @return El camión con el ID proporcionado, o null si no se encuentra.
     * @throws RegistroBorradoException si el camión está marcado como borrado.
     */
    public Camion getCamionById(int id) {
        logger.debug("Buscando camión con ID: {}", id);
        Camion camion = camionRepository.findById(id).orElse(null);
        if (camion != null) {
            if (camion.isBorrado()) {
                logger.warn("El camión con ID {} ha sido borrado y no puede ser usado.", id);
                throw new RegistroBorradoException("El camión con ID " + id + " ha sido borrado.");
            }
            logger.info("Camión encontrado: {} {}", camion.getMarca(), camion.getModelo());
        } else {
            logger.info("No se encontró camión con ID: {}", id);
        }
        return camion;
    }

    /**
     * Guarda un nuevo camión en el repositorio o actualiza uno existente.
     *
     * @param camion El camión a guardar o actualizar.
     * @return El camión guardado o actualizado.
     * @throws IllegalArgumentException Si ya existe un camión con la misma marca y modelo.
     */
    public Camion saveCamion(Camion camion) {
        logger.debug("Guardando camión: Marca={}, Modelo={}", camion.getMarca(), camion.getModelo());
        Optional<Camion> existente = camionRepository.findByMarcaAndModelo(camion.getMarca(), camion.getModelo());
        if (existente.isPresent()) {
            logger.error("Ya existe un camión con marca '{}' y modelo '{}'", camion.getMarca(), camion.getModelo());
            throw new IllegalArgumentException("Ya existe un camión con esa marca y modelo");
        }
        Camion saved = camionRepository.save(camion);
        logger.info("Camión guardado correctamente con ID: {}", saved.getIdCamion());
        return saved;
    }

    /**
     * Elimina de forma lógica un camión del repositorio por su ID.
     * Marca el camión como borrado en lugar de eliminarlo físicamente.
     *
     * @param id El ID del camión a eliminar.
     * @return Mensaje indicando el resultado de la operación.
     * @throws IllegalArgumentException Si el camión no se encuentra.
     */
    public String deleteCamion(int id) {
        logger.debug("Intentando eliminar (lógicamente) camión con ID: {}", id);
        Optional<Camion> camionOpt = camionRepository.findById(id);

        if (camionOpt.isEmpty()) {
            logger.error("No se encontró camión con ID: {}", id);
            throw new IllegalArgumentException("Camión no encontrado.");
        }

        Camion camion = camionOpt.get();

        if (camion.isBorrado()) {
            logger.warn("El camión con ID {} ya estaba marcado como borrado.", id);
            return "El camión ya estaba marcado como borrado.";
        }

        camion.setBorrado(true);
        camionRepository.save(camion);
        logger.info("Camión con ID {} marcado como borrado correctamente.", id);

        return "El camión ha sido dado de baja correctamente.";
    }

    /**
     * Obtiene una lista de todos los camiones registrados en el repositorio,
     * excluyendo los que han sido marcados como borrados.
     *
     * @return Una lista iterable de todos los camiones no borrados.
     */
    public Iterable<Camion> getAllCamiones() {
        logger.debug("Obteniendo todos los camiones no borrados.");
        Iterable<Camion> camiones = camionRepository.findAll()
                .stream()
                .filter(camion -> !camion.isBorrado())
                .toList();
        logger.info("Se encontraron {} camiones no borrados.", ((java.util.Collection<?>) camiones).size());
        return camiones;
    }

    /**
     * Obtiene un camión dado su marca y modelo.
     *
     * @param marca  Marca del camión.
     * @param modelo Modelo del camión.
     * @return El camión que coincide con la marca y modelo indicados, o null si no existe.
     */
    public Camion getCamionByMarcaYModelo(String marca, String modelo) {
        logger.debug("Buscando camión con Marca='{}' y Modelo='{}'.", marca, modelo);
        Camion camion = camionRepository.findByMarcaAndModelo(marca, modelo).orElse(null);
        if (camion == null) {
            logger.info("No se encontró camión con Marca='{}' y Modelo='{}'.", marca, modelo);
        } else {
            logger.info("Camión encontrado con Marca='{}' y Modelo='{}'.", marca, modelo);
        }
        return camion;
    }

    /**
     * Actualiza la disponibilidad de un camión específico.
     *
     * @param idCamion       ID del camión a actualizar.
     * @param disponibilidad Nuevo estado de disponibilidad.
     * @throws IllegalArgumentException Si el camión no se encuentra.
     */
    @Override
    public void actualizarDisponibilidadCamion(int idCamion, boolean disponibilidad) {
        logger.debug("Actualizando disponibilidad del camión con ID {} a {}.", idCamion, disponibilidad);
        Optional<Camion> camionOpt = camionRepository.findById(idCamion);
        if (camionOpt.isEmpty()) {
            logger.error("Camión con ID {} no encontrado para actualizar disponibilidad.", idCamion);
            throw new IllegalArgumentException("Camión no encontrado.");
        }
        Camion camion = camionOpt.get();
        camion.setDisponibilidad(disponibilidad);
        camionRepository.save(camion);
        logger.info("Disponibilidad del camión con ID {} actualizada a {}.", idCamion, disponibilidad);
    }
}
