package com.anher97.proyectoahsdm2e.service;

import com.anher97.proyectoahsdm2e.entity.Camion;
import com.anher97.proyectoahsdm2e.repository.CamionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CamionService {

    private final CamionRepository camionRepository;

    @Autowired
    public CamionService(CamionRepository camionRepository) {
        this.camionRepository = camionRepository;
    }

    public Camion getCamionById(int id) {
        return camionRepository.findById(id).orElse(null);
    }

    public Camion saveCamion(Camion camion) {
        return camionRepository.save(camion);
    }

    public void deleteCamion(int id) {
        camionRepository.deleteById(id);
    }

    public Iterable<Camion> getAllCamiones() {
        return camionRepository.findAll();
    }
}
