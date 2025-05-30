package com.anher97.proyectoahsdm2e.repository;

import com.anher97.proyectoahsdm2e.entity.Valoracion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositorio para la entidad {@link Valoracion}.
 * Proporciona métodos CRUD y consultas específicas para gestionar valoraciones.
 */
public interface ValoracionRepository extends JpaRepository<Valoracion, Integer> {

    /**
     * Obtiene una lista de valoraciones asociadas a un camión por su ID.
     *
     * @param idCamion El ID del camión.
     * @return Lista de valoraciones para el camión especificado.
     */
    List<Valoracion> findByCamion_IdCamion(int idCamion);

    /**
     * Obtiene una lista de valoraciones realizadas por un usuario por su ID.
     *
     * @param usuarioId El ID del usuario.
     * @return Lista de valoraciones realizadas por el usuario especificado.
     */
    List<Valoracion> findByUsuario_IdUsuario(int usuarioId);
}
