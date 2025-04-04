package com.anher97.proyectoahsdm2e.service;

import com.anher97.proyectoahsdm2e.entity.Camion;
import com.anher97.proyectoahsdm2e.entity.Usuario;
import com.anher97.proyectoahsdm2e.entity.Valoracion;
import com.anher97.proyectoahsdm2e.repository.CamionRepository;
import com.anher97.proyectoahsdm2e.repository.UsuarioRepository;
import com.anher97.proyectoahsdm2e.repository.ValoracionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ValoracionService {

    private final ValoracionRepository valoracionRepository;
    private final CamionRepository camionRepository;
    private final UsuarioRepository usuarioRepository;

    @Autowired
    public ValoracionService(ValoracionRepository valoracionRepository, CamionRepository camionRepository, UsuarioRepository usuarioRepository) {
        this.valoracionRepository = valoracionRepository;
        this.camionRepository = camionRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // Crear una nueva valoración
    public Valoracion crearValoracion(int camionId, int usuarioId, String comentario, int puntuacion) {
        if (puntuacion < 1 || puntuacion > 5) {
            throw new IllegalArgumentException("La puntuación debe ser entre 1 y 5.");
        }

        Optional<Camion> camionOpt = camionRepository.findById(camionId);
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(usuarioId);

        if (camionOpt.isEmpty() || usuarioOpt.isEmpty()) {
            throw new IllegalArgumentException("Camión o Usuario no encontrados.");
        }

        Camion camion = camionOpt.get();
        Usuario usuario = usuarioOpt.get();

        Valoracion valoracion = new Valoracion();
        valoracion.setCamion(camion);
        valoracion.setUsuario(usuario);
        valoracion.setComentario(comentario);
        valoracion.setPuntuacion(puntuacion);

        return valoracionRepository.save(valoracion);
    }

    // Obtener todas las valoraciones de un camion
    public List<Valoracion> obtenerValoracionesDeCamion(int camionId) {
        return valoracionRepository.findByCamion_IdCamion(camionId);
    }
}
