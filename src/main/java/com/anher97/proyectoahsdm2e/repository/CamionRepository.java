package com.anher97.proyectoahsdm2e.repository;

import com.anher97.proyectoahsdm2e.entity.Camion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CamionRepository extends JpaRepository<Camion, Integer> {

    Camion findByMarca(String marca);

    Optional<Camion> findByMarcaAndModelo(String marca, String modelo);


}
