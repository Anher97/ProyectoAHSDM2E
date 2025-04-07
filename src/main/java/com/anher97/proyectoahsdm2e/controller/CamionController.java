package com.anher97.proyectoahsdm2e.controller;

import com.anher97.proyectoahsdm2e.entity.Camion;
import com.anher97.proyectoahsdm2e.service.CamionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/camiones")
public class CamionController {

    private final CamionService camionService;

    @Autowired
    public CamionController(CamionService camionService) {
        this.camionService = camionService;
    }

    // Obtener un camión por su ID
    @GetMapping("/{id}")
    public ResponseEntity<Camion> getCamionById(@PathVariable int id) {
        Camion camion = camionService.getCamionById(id);
        return camion != null ? ResponseEntity.ok(camion) : ResponseEntity.notFound().build();
    }

    // Crear un nuevo camión
    @PostMapping("/crear")
    public ResponseEntity<Camion> createCamion(@RequestBody Camion camion) {
        Camion nuevoCamion = camionService.saveCamion(camion);
        return ResponseEntity.status(201).body(nuevoCamion);
    }

    // Eliminar un camión por su ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCamion(@PathVariable int id) {
        camionService.deleteCamion(id);
        return ResponseEntity.noContent().build();
    }

    // Obtener lista de camiones
    @GetMapping
    public ResponseEntity<Iterable<Camion>> getAllCamiones() {
        Iterable<Camion> camiones = camionService.getAllCamiones();
        return ResponseEntity.ok(camiones);
    }
}
