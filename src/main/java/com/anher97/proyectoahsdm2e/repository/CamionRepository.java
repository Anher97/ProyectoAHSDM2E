package com.anher97.proyectoahsdm2e.repository;

import com.anher97.proyectoahsdm2e.entity.Camion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositorio para la entidad {@link Camion}.
 * Proporciona métodos CRUD y consultas personalizadas relacionadas con los camiones.
 */
@Repository
public interface CamionRepository extends JpaRepository<Camion, Integer> {

    /**
     * Busca un camión por su marca.
     *
     * @param marca La marca del camión.
     * @return El camión que coincide con la marca proporcionada.
     */
    Camion findByMarca(String marca);

    /**
     * Busca un camión que coincida con una marca y modelo específicos.
     *
     * @param marca  La marca del camión.
     * @param modelo El modelo del camión.
     * @return Un {@link Optional} que puede contener el camión si se encuentra.
     */
    Optional<Camion> findByMarcaAndModelo(String marca, String modelo);
}
