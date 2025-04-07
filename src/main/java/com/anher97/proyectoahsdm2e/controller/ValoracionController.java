package com.anher97.proyectoahsdm2e.controller;

import com.anher97.proyectoahsdm2e.entity.Valoracion;
import com.anher97.proyectoahsdm2e.service.ValoracionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/valoraciones")
public class ValoracionController {

    private final ValoracionService valoracionService;

    @Autowired
    public ValoracionController(ValoracionService valoracionService) {
        this.valoracionService = valoracionService;
    }

    // Crear una nueva valoración
    @PostMapping
    public ResponseEntity<Valoracion> crearValoracion(@RequestParam("camionId") int camionId,
                                                      @RequestParam("usuarioId") int usuarioId,
                                                      @RequestParam("comentario") String comentario,
                                                      @RequestParam("puntuacion") int puntuacion) {
        try {
            Valoracion nuevaValoracion = valoracionService.crearValoracion(camionId, usuarioId, comentario, puntuacion);
            return new ResponseEntity<>(nuevaValoracion, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    // Obtener todas las valoraciones de un camión
    @GetMapping("/camion/{camionId}")
    public ResponseEntity<List<Valoracion>> obtenerValoracionesDeCamion(@PathVariable("camionId") int camionId) {
        List<Valoracion> valoraciones = valoracionService.obtenerValoracionesDeCamion(camionId);
        if (valoraciones.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(valoraciones, HttpStatus.OK);
    }
}
