package com.anher97.proyectoahsdm2e.repository;

import com.anher97.proyectoahsdm2e.entity.Alquiler;
import com.anher97.proyectoahsdm2e.entity.Camion;
import com.anher97.proyectoahsdm2e.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlquilerRepository extends JpaRepository<Alquiler, Integer> {
    List<Alquiler> findByUsuario(Usuario usuario);
    List<Alquiler> findByCamion(Camion camion);
}
