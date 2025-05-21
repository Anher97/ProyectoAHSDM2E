package com.anher97.proyectoahsdm2e.service;

import com.anher97.proyectoahsdm2e.entity.Camion;

public interface CamionService {
    Camion getCamionById(int id);
    Camion saveCamion(Camion camion);
    String deleteCamion(int id);
    Iterable<Camion> getAllCamiones();
    Camion getCamionByMarcaYModelo(String marca, String modelo);
    void actualizarDisponibilidadCamion(int idCamion, boolean disponibilidad);

}
