package com.anher97.proyectoahsdm2e.service;

import com.anher97.proyectoahsdm2e.entity.Camion;
import com.anher97.proyectoahsdm2e.exception.RegistroBorradoException;
import com.anher97.proyectoahsdm2e.repository.CamionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Servicio encargado de gestionar las operaciones relacionadas con los camiones.
 * Este servicio permite obtener, guardar, eliminar y listar camiones.
 */
@Service
public class CamionServiceImpl implements CamionService {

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
     *
     * <p>
     *  Si el camión se encuentra y ha sido borrado, se lanza una excepción {@link RegistroBorradoException}.
     * </p>
     *
     * @param id El ID del camión.
     * @return El camión con el ID proporcionado, o null si no se encuentra.
     */
    public Camion getCamionById(int id) {
        Camion camion = camionRepository.findById(id).orElse(null);
        if (camion != null && camion.isBorrado()) {
            throw new RegistroBorradoException("El ListaCamiones con ID " + id + " ha sido borrado.");
        }
        return camion;
    }

    /**
     * Guarda un nuevo camión en el repositorio o actualiza uno existente.
     *
     * @param camion El camión a guardar o actualizar.
     * @return El camión guardado o actualizado.
     */
    public Camion saveCamion(Camion camion) {
        Optional<Camion> existente = camionRepository.findByMarcaAndModelo(camion.getMarca(), camion.getModelo());
        if (existente.isPresent()) {
            throw new IllegalArgumentException("Ya existe un camión con esa marca y modelo");
        }
        return camionRepository.save(camion);
    }

    /**
     * Elimina de forma lógica un camión del repositorio por su ID.
     *
     * @param id El ID del camión a eliminar.
     */
    public String deleteCamion(int id) {
        Optional<Camion> camionOpt = camionRepository.findById(id);

        if (camionOpt.isEmpty()) {
            throw new IllegalArgumentException("Camión no encontrado.");
        }

        Camion camion = camionOpt.get();

        if (camion.isBorrado()) {
            return "El camión ya estaba marcado como borrado.";
        }
            camion.setBorrado(true);
            camionRepository.save(camion);

            return "El camión ha sido dado de baja correctamente.";
    }

    /**
     * Obtiene una lista de todos los camiones registrados en el repositorio.
     * <p>
     * Los camiones que han sido borrados se excluyen de la lista.
     * </p>
     *
     * @return Una lista iterable de todos los camiones.
     */
    public Iterable<Camion> getAllCamiones() {
        return camionRepository.findAll()
                .stream()
                .filter(camion -> !camion.isBorrado()
                ).toList();
    }

    public Camion getCamionByMarcaYModelo(String marca, String modelo) {
        return camionRepository.findByMarcaAndModelo(marca, modelo).orElse(null);
    }

    @Override
    public void actualizarDisponibilidadCamion(int idCamion, boolean disponibilidad) {
        Optional<Camion> camionOpt = camionRepository.findById(idCamion);
        if (camionOpt.isEmpty()) {
            throw new IllegalArgumentException("Camión no encontrado.");
        }
        Camion camion = camionOpt.get();
        camion.setDisponibilidad(disponibilidad);
        camionRepository.save(camion);
    }

}
