package com.anher97.proyectoahsdm2e.repository;

import com.anher97.proyectoahsdm2e.entity.Alquiler;
import com.anher97.proyectoahsdm2e.entity.Camion;
import com.anher97.proyectoahsdm2e.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio para la entidad {@link Alquiler}.
 * Proporciona operaciones CRUD y consultas específicas utilizando Spring Data JPA.
 */
@Repository
public interface AlquilerRepository extends JpaRepository<Alquiler, Integer> {

    /**
     * Busca todos los alquileres realizados por un usuario específico.
     *
     * @param usuario El usuario cuyas reservas se desean obtener.
     * @return Lista de alquileres asociados al usuario.
     */
    List<Alquiler> findByUsuario(Usuario usuario);

    /**
     * Busca todos los alquileres asociados a un camión específico.
     *
     * @param camion El camión cuyos alquileres se desean obtener.
     * @return Lista de alquileres asociados al camión.
     */
    List<Alquiler> findByCamion(Camion camion);
}
