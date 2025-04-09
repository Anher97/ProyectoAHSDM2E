package com.anher97.proyectoahsdm2e.repository;

import com.anher97.proyectoahsdm2e.entity.Valoracion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ValoracionRepository extends JpaRepository<Valoracion, Integer> {
    // Cambia el nombre del método a findByCamion_IdCamion
    List<Valoracion> findByCamion_IdCamion(int idCamion);

    List<Valoracion> findByUsuario_IdUsuario(int usuarioId);
}
