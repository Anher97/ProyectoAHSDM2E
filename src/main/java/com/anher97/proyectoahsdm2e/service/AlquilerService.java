package com.anher97.proyectoahsdm2e.service;

import com.anher97.proyectoahsdm2e.entity.Alquiler;
import com.anher97.proyectoahsdm2e.entity.Camion;
import com.anher97.proyectoahsdm2e.entity.Usuario;
import com.anher97.proyectoahsdm2e.repository.AlquilerRepository;
import com.anher97.proyectoahsdm2e.repository.CamionRepository;
import com.anher97.proyectoahsdm2e.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class AlquilerService {

    private final AlquilerRepository alquilerRepository;
    private final UsuarioRepository usuarioRepository;
    private final CamionRepository camionRepository;

    @Autowired
    public AlquilerService(AlquilerRepository alquilerRepository, UsuarioRepository usuarioRepository, CamionRepository camionRepository) {
        this.alquilerRepository = alquilerRepository;
        this.usuarioRepository = usuarioRepository;
        this.camionRepository = camionRepository;
    }

    public Alquiler realizarAlquiler(int usuarioId, int camionId, LocalDate fechaInicio, LocalDate fechaFin) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(usuarioId);
        Optional<Camion> camionOpt = camionRepository.findById(camionId);

        if (usuarioOpt.isEmpty() || camionOpt.isEmpty()) {
            throw new IllegalArgumentException("Usuario o Camión no encontrado.");
        }

        Usuario usuario = usuarioOpt.get();
        Camion camion = camionOpt.get();

        if (!camion.isDisponibilidad()) {
            throw new IllegalStateException("El camión no está disponible para el alquiler.");
        }

        long diasAlquiler = ChronoUnit.DAYS.between(fechaInicio, fechaFin);
        if (diasAlquiler <= 0) {
            throw new IllegalArgumentException("Las fechas de alquiler no son válidas.");
        }

        double total = diasAlquiler * camion.getPrecioPorDia();

        // Crear el alquiler
        Alquiler alquiler = new Alquiler();
        alquiler.setUsuario(usuario);
        alquiler.setCamion(camion);
        alquiler.setFechaInicio(fechaInicio);
        alquiler.setFechaFin(fechaFin);
        alquiler.setTotal(total);
        alquiler.setEstado(Alquiler.Estado.PENDIENTE);  // El estado puede ser "Pendiente", "Confirmado", "Finalizado", etc.

        // Actualizar disponibilidad del camión
        camion.setDisponibilidad(false);
        camionRepository.save(camion);

        return alquilerRepository.save(alquiler);
    }

    public Alquiler obtenerAlquiler(int alquilerId) {
        return alquilerRepository.findById(alquilerId).orElseThrow(() -> new IllegalArgumentException("Alquiler no encontrado"));
    }

    public Alquiler cambiarEstado(int alquilerId, Alquiler.Estado nuevoEstado) {
        Alquiler alquiler = obtenerAlquiler(alquilerId);
        alquiler.setEstado(nuevoEstado);
        return alquilerRepository.save(alquiler);
    }

    public List<Alquiler> obtenerAlquileresPorCamion(int camionId) {
        Optional<Camion> camionOpt = camionRepository.findById(camionId);
        if (camionOpt.isEmpty()) {
            throw new IllegalArgumentException("Camión no encontrado.");
        }

        Camion camion = camionOpt.get();
        return alquilerRepository.findByCamion(camion);
        // Usa el método actualizado que toma un Camion como argumento
    }

    public List<Alquiler> obtenerAlquileresPorUsuario(int usuarioId) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(usuarioId);
        if (usuarioOpt.isEmpty()) {
            throw new IllegalArgumentException("Usuario no encontrado.");
        }

        Usuario usuario = usuarioOpt.get();
        return alquilerRepository.findByUsuario(usuario);  // Usa el método actualizado que toma un Usuario como argumento
    }

}
