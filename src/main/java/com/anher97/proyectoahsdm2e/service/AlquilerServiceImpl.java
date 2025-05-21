package com.anher97.proyectoahsdm2e.service;

import com.anher97.proyectoahsdm2e.dto.AlquilerListDTO;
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
import java.util.stream.Collectors;

/**
 * Servicio encargado de gestionar las operaciones relacionadas con los alquileres de camiones.
 * Este servicio proporciona métodos para realizar, obtener y actualizar los alquileres, así como consultar los alquileres de un camión o un usuario específico.
 */
@Service
public class AlquilerServiceImpl implements AlquilerService {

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
     */
    @Autowired
    public AlquilerServiceImpl(AlquilerRepository alquilerRepository, UsuarioRepository usuarioRepository, CamionRepository camionRepository, CamionService camionService) {
        this.alquilerRepository = alquilerRepository;
        this.usuarioRepository = usuarioRepository;
        this.camionRepository = camionRepository;
        this.camionService = camionService;
    }

    /**
     * Realiza un alquiler de un camión a un usuario. El alquiler solo se puede realizar si el camión está disponible
     * y las fechas proporcionadas son válidas.
     *
     * @param usuarioId  El ID del usuario que realiza el alquiler.
     * @param camionId   El ID del camión a alquilar.
     * @param fechaInicio La fecha de inicio del alquiler.
     * @param fechaFin    La fecha de fin del alquiler.
     * @return El alquiler realizado con los detalles correspondientes.
     * @throws IllegalArgumentException Si el usuario o el camión no existen, o si las fechas de alquiler no son válidas.
     * @throws IllegalStateException    Si el camión no está disponible.
     */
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

    /**
     * Obtiene un alquiler por su ID.
     *
     * @param alquilerId El ID del alquiler.
     * @return El alquiler correspondiente al ID proporcionado.
     * @throws IllegalArgumentException Si no se encuentra un alquiler con el ID proporcionado.
     */
    public Alquiler obtenerAlquiler(int alquilerId) {
        return alquilerRepository.findById(alquilerId).orElseThrow(() -> new IllegalArgumentException("Alquiler no encontrado"));
    }


    public void cambiarEstadoAlquiler(int idAlquiler, String nuevoEstadoString) {
        Alquiler alquiler = alquilerRepository.findById(idAlquiler)
                .orElseThrow(() -> new RuntimeException("Alquiler no encontrado"));

        // Convertir String a enum Estado
        Alquiler.Estado nuevoEstadoEnum;
        try {
            nuevoEstadoEnum = Alquiler.Estado.valueOf(nuevoEstadoString.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Estado inválido: " + nuevoEstadoString);
        }

        alquiler.setEstado(Alquiler.Estado.valueOf(nuevoEstadoString));
        alquilerRepository.save(alquiler);

        // Cambiar disponibilidad según el estado:
        boolean disponible = false;

        if (nuevoEstadoEnum == Alquiler.Estado.FINALIZADO || nuevoEstadoEnum == Alquiler.Estado.CANCELADO) {
            disponible = true;  // El camión queda disponible
        }

        camionService.actualizarDisponibilidadCamion(alquiler.getCamion().getIdCamion(), disponible);
    }


    /**
     * Obtiene todos los alquileres asociados a un camión específico.
     *
     * @param camionId El ID del camión.
     * @return Una lista de alquileres asociados al camión.
     * @throws IllegalArgumentException Si no se encuentra un camión con el ID proporcionado.
     */
    public List<Alquiler> obtenerAlquileresPorCamion(int camionId) {
        Optional<Camion> camionOpt = camionRepository.findById(camionId);
        if (camionOpt.isEmpty()) {
            throw new IllegalArgumentException("Camión no encontrado.");
        }

        Camion camion = camionOpt.get();
        return alquilerRepository.findByCamion(camion);  // Usa el método actualizado que toma un Camion como argumento
    }

    /**
     * Obtiene todos los alquileres asociados a un usuario específico.
     *
     * @param usuarioId El ID del usuario.
     * @return Una lista de alquileres asociados al usuario.
     * @throws IllegalArgumentException Si no se encuentra un usuario con el ID proporcionado.
     */
    public List<Alquiler> obtenerAlquileresPorUsuario(int usuarioId) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(usuarioId);
        if (usuarioOpt.isEmpty()) {
            throw new IllegalArgumentException("Usuario no encontrado.");
        }

        Usuario usuario = usuarioOpt.get();
        return alquilerRepository.findByUsuario(usuario);  // Usa el método actualizado que toma un Usuario como argumento
    }

    public List<AlquilerListDTO> listarAlquileres() {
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
