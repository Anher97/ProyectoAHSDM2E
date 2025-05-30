package com.anher97.proyectoahsdm2e.service;

import com.anher97.proyectoahsdm2e.entity.Camion;
import com.anher97.proyectoahsdm2e.entity.Usuario;
import com.anher97.proyectoahsdm2e.entity.Valoracion;
import com.anher97.proyectoahsdm2e.repository.CamionRepository;
import com.anher97.proyectoahsdm2e.repository.UsuarioRepository;
import com.anher97.proyectoahsdm2e.repository.ValoracionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Implementación del servicio {@link ValoracionService} encargado de gestionar
 * las operaciones relacionadas con las valoraciones de camiones por parte de usuarios.
 */
@Service
public class ValoracionServiceImpl implements ValoracionService {

    private static final Logger log = LoggerFactory.getLogger(ValoracionServiceImpl.class);

    private final ValoracionRepository valoracionRepository;
    private final CamionRepository camionRepository;
    private final UsuarioRepository usuarioRepository;

    /**
     * Constructor que inyecta los repositorios necesarios para el servicio de valoraciones.
     *
     * @param valoracionRepository El repositorio de valoraciones.
     * @param camionRepository     El repositorio de camiones.
     * @param usuarioRepository    El repositorio de usuarios.
     */
    @Autowired
    public ValoracionServiceImpl(ValoracionRepository valoracionRepository, CamionRepository camionRepository, UsuarioRepository usuarioRepository) {
        this.valoracionRepository = valoracionRepository;
        this.camionRepository = camionRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Valoracion crearValoracion(int camionId, int usuarioId, String comentario, int puntuacion) {
        log.info("Creando valoración para Camión ID {} por Usuario ID {}", camionId, usuarioId);

        if (puntuacion < 1 || puntuacion > 5) {
            log.warn("Puntuación inválida: {}", puntuacion);
            throw new IllegalArgumentException("La puntuación debe ser entre 1 y 5.");
        }

        Optional<Camion> camionOpt = camionRepository.findById(camionId);
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(usuarioId);

        if (camionOpt.isEmpty() || usuarioOpt.isEmpty()) {
            log.error("Camión o Usuario no encontrados (camionId={}, usuarioId={})", camionId, usuarioId);
            throw new IllegalArgumentException("Camión o Usuario no encontrados.");
        }

        Camion camion = camionOpt.get();
        Usuario usuario = usuarioOpt.get();

        Valoracion valoracion = new Valoracion();
        valoracion.setCamion(camion);
        valoracion.setUsuario(usuario);
        valoracion.setComentario(comentario);
        valoracion.setPuntuacion(puntuacion);

        Valoracion guardada = valoracionRepository.save(valoracion);
        log.info("Valoración creada con ID {}", guardada.getIdValoracion());
        return guardada;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Valoracion> obtenerValoracionesDeCamion(int camionId) {
        log.debug("Obteniendo valoraciones para Camión ID {}", camionId);
        return valoracionRepository.findByCamion_IdCamion(camionId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Valoracion> obtenerValoracionesDeUsuario(int usuarioId) {
        log.debug("Obteniendo valoraciones para Usuario ID {}", usuarioId);
        return valoracionRepository.findByUsuario_IdUsuario(usuarioId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Valoracion crearValoracionPorNombre(String marca, String modelo, String apodo, String comentario, int puntuacion) {
        log.info("Creando valoración para Camión [{} {}] por Usuario [{}]", marca, modelo, apodo);

        if (puntuacion < 1 || puntuacion > 5) {
            log.warn("Puntuación inválida: {}", puntuacion);
            throw new IllegalArgumentException("La puntuación debe ser entre 1 y 5.");
        }

        Optional<Camion> camionOpt = camionRepository.findByMarcaAndModelo(marca, modelo);
        Optional<Usuario> usuarioOpt = usuarioRepository.findByApodo(apodo);

        if (camionOpt.isEmpty() || usuarioOpt.isEmpty()) {
            log.error("Camión o Usuario no encontrados (marca={}, modelo={}, apodo={})", marca, modelo, apodo);
            throw new IllegalArgumentException("Camión o Usuario no encontrados.");
        }

        Valoracion valoracion = new Valoracion();
        valoracion.setCamion(camionOpt.get());
        valoracion.setUsuario(usuarioOpt.get());
        valoracion.setComentario(comentario);
        valoracion.setPuntuacion(puntuacion);

        Valoracion guardada = valoracionRepository.save(valoracion);
        log.info("Valoración creada con ID {}", guardada.getIdValoracion());
        return guardada;
    }
}
