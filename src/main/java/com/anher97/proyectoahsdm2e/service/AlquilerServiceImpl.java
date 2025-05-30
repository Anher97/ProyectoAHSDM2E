package com.anher97.proyectoahsdm2e.service;

import com.anher97.proyectoahsdm2e.dto.AlquilerListDTO;
import com.anher97.proyectoahsdm2e.entity.Alquiler;
import com.anher97.proyectoahsdm2e.entity.Camion;
import com.anher97.proyectoahsdm2e.entity.Usuario;
import com.anher97.proyectoahsdm2e.repository.AlquilerRepository;
import com.anher97.proyectoahsdm2e.repository.CamionRepository;
import com.anher97.proyectoahsdm2e.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementación del servicio encargado de gestionar las operaciones relacionadas con los alquileres de camiones.
 * Proporciona métodos para realizar un alquiler, obtener alquileres por ID, usuario o camión,
 * cambiar el estado de un alquiler y listar todos los alquileres en formato DTO.
 */
@Service
public class AlquilerServiceImpl implements AlquilerService {

    private static final Logger logger = LoggerFactory.getLogger(AlquilerServiceImpl.class);

    private final AlquilerRepository alquilerRepository;
    private final UsuarioRepository usuarioRepository;
    private final CamionRepository camionRepository;
    private final CamionService camionService;

    /**
     * Constructor que inyecta las dependencias necesarias para el servicio de alquiler.
     *
     * @param alquilerRepository El repositorio de alquileres.
     * @param usuarioRepository  El repositorio de usuarios.
     * @param camionRepository   El repositorio de camiones.
     * @param camionService      Servicio para gestionar camiones.
     */
    @Autowired
    public AlquilerServiceImpl(AlquilerRepository alquilerRepository, UsuarioRepository usuarioRepository,
                               CamionRepository camionRepository, CamionService camionService) {
        this.alquilerRepository = alquilerRepository;
        this.usuarioRepository = usuarioRepository;
        this.camionRepository = camionRepository;
        this.camionService = camionService;
    }

    /**
     * Realiza un alquiler de un camión a un usuario entre las fechas indicadas.
     * Verifica la existencia del usuario y camión, disponibilidad del camión y validez de fechas.
     * Calcula el costo total basado en el precio por día del camión.
     * Actualiza la disponibilidad del camión al confirmar el alquiler.
     *
     * @param usuarioId   ID del usuario que realiza el alquiler.
     * @param camionId    ID del camión a alquilar.
     * @param fechaInicio Fecha de inicio del alquiler.
     * @param fechaFin    Fecha de fin del alquiler.
     * @return El objeto Alquiler creado y persistido.
     * @throws IllegalArgumentException Si el usuario o camión no existen o las fechas son inválidas.
     * @throws IllegalStateException    Si el camión no está disponible.
     */
    public Alquiler realizarAlquiler(int usuarioId, int camionId, LocalDate fechaInicio, LocalDate fechaFin) {
        logger.info("Intentando realizar alquiler - UsuarioID: {}, CamionID: {}, FechaInicio: {}, FechaFin: {}",
                usuarioId, camionId, fechaInicio, fechaFin);

        Optional<Usuario> usuarioOpt = usuarioRepository.findById(usuarioId);
        Optional<Camion> camionOpt = camionRepository.findById(camionId);

        if (usuarioOpt.isEmpty() || camionOpt.isEmpty()) {
            logger.error("Usuario o Camión no encontrado (usuarioId={}, camionId={})", usuarioId, camionId);
            throw new IllegalArgumentException("Usuario o Camión no encontrado.");
        }

        Usuario usuario = usuarioOpt.get();
        Camion camion = camionOpt.get();

        if (!camion.isDisponibilidad()) {
            logger.warn("Camión no disponible para alquiler (camionId={})", camionId);
            throw new IllegalStateException("El camión no está disponible para el alquiler.");
        }

        long diasAlquiler = ChronoUnit.DAYS.between(fechaInicio, fechaFin) + 1;
        if (diasAlquiler <= 0) {
            logger.error("Fechas de alquiler inválidas: fechaInicio={}, fechaFin={}", fechaInicio, fechaFin);
            throw new IllegalArgumentException("Las fechas de alquiler no son válidas.");
        }

        double total = diasAlquiler * camion.getPrecioPorDia();

        Alquiler alquiler = new Alquiler();
        alquiler.setUsuario(usuario);
        alquiler.setCamion(camion);
        alquiler.setFechaInicio(fechaInicio);
        alquiler.setFechaFin(fechaFin);
        alquiler.setTotal(total);
        alquiler.setEstado(Alquiler.Estado.PENDIENTE);

        camion.setDisponibilidad(false);
        camionRepository.save(camion);

        Alquiler alquilerGuardado = alquilerRepository.save(alquiler);
        logger.info("Alquiler realizado correctamente con ID: {}", alquilerGuardado.getIdAlquiler());
        return alquilerGuardado;
    }

    /**
     * Obtiene un alquiler por su identificador único.
     *
     * @param alquilerId ID del alquiler a obtener.
     * @return El objeto Alquiler correspondiente.
     * @throws IllegalArgumentException Si no existe un alquiler con el ID proporcionado.
     */
    public Alquiler obtenerAlquiler(int alquilerId) {
        logger.debug("Obteniendo alquiler por ID: {}", alquilerId);
        return alquilerRepository.findById(alquilerId)
                .orElseThrow(() -> {
                    logger.error("Alquiler no encontrado para ID: {}", alquilerId);
                    return new IllegalArgumentException("Alquiler no encontrado");
                });
    }

    /**
     * Cambia el estado de un alquiler dado su ID y el nuevo estado en formato String.
     * También actualiza la disponibilidad del camión asociado según el estado final.
     *
     * @param idAlquiler        ID del alquiler a modificar.
     * @param nuevoEstadoString Nuevo estado en formato String (debe coincidir con los valores del enum {@link Alquiler.Estado}).
     * @throws RuntimeException         Si no se encuentra el alquiler.
     * @throws IllegalArgumentException Si el estado es inválido.
     */
    public void cambiarEstadoAlquiler(int idAlquiler, String nuevoEstadoString) {
        logger.info("Cambiando estado del alquiler ID: {} a '{}'", idAlquiler, nuevoEstadoString);

        Alquiler alquiler = alquilerRepository.findById(idAlquiler)
                .orElseThrow(() -> {
                    logger.error("Alquiler no encontrado para ID: {}", idAlquiler);
                    return new RuntimeException("Alquiler no encontrado");
                });

        Alquiler.Estado nuevoEstadoEnum;
        try {
            nuevoEstadoEnum = Alquiler.Estado.valueOf(nuevoEstadoString.toUpperCase());
        } catch (IllegalArgumentException e) {
            logger.error("Estado inválido recibido: {}", nuevoEstadoString);
            throw new IllegalArgumentException("Estado inválido: " + nuevoEstadoString);
        }

        alquiler.setEstado(nuevoEstadoEnum);
        alquilerRepository.save(alquiler);
        logger.debug("Estado del alquiler ID: {} cambiado a {}", idAlquiler, nuevoEstadoEnum);

        boolean disponible = (nuevoEstadoEnum == Alquiler.Estado.FINALIZADO || nuevoEstadoEnum == Alquiler.Estado.CANCELADO);

        camionService.actualizarDisponibilidadCamion(alquiler.getCamion().getIdCamion(), disponible);
        logger.info("Disponibilidad del camión ID: {} actualizada a {}", alquiler.getCamion().getIdCamion(), disponible);
    }

    /**
     * Obtiene una lista de todos los alquileres asociados a un camión específico.
     *
     * @param camionId ID del camión.
     * @return Lista de alquileres para el camión indicado.
     * @throws IllegalArgumentException Si el camión no existe.
     */
    public List<Alquiler> obtenerAlquileresPorCamion(int camionId) {
        logger.debug("Obteniendo alquileres para camión ID: {}", camionId);
        Optional<Camion> camionOpt = camionRepository.findById(camionId);
        if (camionOpt.isEmpty()) {
            logger.error("Camión no encontrado para ID: {}", camionId);
            throw new IllegalArgumentException("Camión no encontrado.");
        }

        Camion camion = camionOpt.get();
        return alquilerRepository.findByCamion(camion);
    }

    /**
     * Obtiene una lista de todos los alquileres asociados a un usuario específico.
     *
     * @param usuarioId ID del usuario.
     * @return Lista de alquileres para el usuario indicado.
     * @throws IllegalArgumentException Si el usuario no existe.
     */
    public List<Alquiler> obtenerAlquileresPorUsuario(int usuarioId) {
        logger.debug("Obteniendo alquileres para usuario ID: {}", usuarioId);
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(usuarioId);
        if (usuarioOpt.isEmpty()) {
            logger.error("Usuario no encontrado para ID: {}", usuarioId);
            throw new IllegalArgumentException("Usuario no encontrado.");
        }

        Usuario usuario = usuarioOpt.get();
        return alquilerRepository.findByUsuario(usuario);
    }

    /**
     * Obtiene una lista con todos los alquileres en formato {@link AlquilerListDTO}.
     *
     * @return Lista de alquileres transformados en DTO para presentación.
     */
    public List<AlquilerListDTO> listarAlquileres() {
        logger.debug("Listando todos los alquileres en formato DTO");
        List<Alquiler> alquileres = alquilerRepository.findAll();

        return alquileres.stream().map(alquiler -> new AlquilerListDTO(
                alquiler.getIdAlquiler(),
                alquiler.getUsuario().getApodo(),
                alquiler.getUsuario().getNombre() + " " + alquiler.getUsuario().getApellido(),
                alquiler.getCamion().getModelo(),
                alquiler.getCamion().getMarca(),
                alquiler.getFechaInicio(),
                alquiler.getFechaFin(),
                alquiler.getEstado().name()
        )).collect(Collectors.toList());
    }
}
