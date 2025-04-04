package com.anher97.proyectoahsdm2e.controller;

import com.anher97.proyectoahsdm2e.entity.Alquiler;
import com.anher97.proyectoahsdm2e.service.AlquilerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/alquileres")
public class AlquilerController {

    private final AlquilerService alquilerService;

    @Autowired
    public AlquilerController(AlquilerService alquilerService) {
        this.alquilerService = alquilerService;
    }

    // 1. Realizar un alquiler (POST)
    @PostMapping("/realizar")
    public ResponseEntity<Alquiler> realizarAlquiler(
            @RequestParam int usuarioId,
            @RequestParam int camionId,
            @RequestParam String fechaInicio,
            @RequestParam String fechaFin) {

        // Convertir las fechas de String a LocalDate
        LocalDate fechaInicioDate = LocalDate.parse(fechaInicio);
        LocalDate fechaFinDate = LocalDate.parse(fechaFin);

        try {
            // Llamar al servicio para realizar el alquiler
            Alquiler alquiler = alquilerService.realizarAlquiler(usuarioId, camionId, fechaInicioDate, fechaFinDate);
            return new ResponseEntity<>(alquiler, HttpStatus.CREATED);
        } catch (IllegalArgumentException | IllegalStateException e) {
            // Manejar excepciones, como usuario o camión no encontrado, o camión no disponible
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }

    // 2. Obtener alquiler por ID (GET)
    @GetMapping("/{alquilerId}")
    public ResponseEntity<Alquiler> obtenerAlquiler(@PathVariable int alquilerId) {
        try {
            Alquiler alquiler = alquilerService.obtenerAlquiler(alquilerId);
            return new ResponseEntity<>(alquiler, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            // Si no se encuentra el alquiler
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
    }

    // 3. Obtener alquileres por usuario (GET)
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<Alquiler>> obtenerAlquileresPorUsuario(@PathVariable int usuarioId) {
        try {
            List<Alquiler> alquileres = alquilerService.obtenerAlquileresPorUsuario(usuarioId);
            return new ResponseEntity<>(alquileres, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            // Si no se encuentra el usuario
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
    }

    // 4. Cambiar estado del alquiler (PUT)
    @PutMapping("/{alquilerId}/estado")
    public ResponseEntity<Alquiler> cambiarEstadoAlquiler(
            @PathVariable int alquilerId,
            @RequestParam String nuevoEstado) {

        try {
            Alquiler.Estado estado = Alquiler.Estado.valueOf(nuevoEstado.toUpperCase());
            Alquiler alquilerActualizado = alquilerService.cambiarEstado(alquilerId, estado);
            return new ResponseEntity<>(alquilerActualizado, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            // Si no se encuentra el alquiler o el estado es inválido
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }
}
