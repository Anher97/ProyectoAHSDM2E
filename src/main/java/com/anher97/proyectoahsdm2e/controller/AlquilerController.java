package com.anher97.proyectoahsdm2e.controller;

import com.anher97.proyectoahsdm2e.dto.AlquilerListDTO;
import com.anher97.proyectoahsdm2e.dto.CambioEstadoAlquilerDTO;
import com.anher97.proyectoahsdm2e.entity.Alquiler;
import com.anher97.proyectoahsdm2e.entity.Usuario;
import com.anher97.proyectoahsdm2e.repository.UsuarioRepository;
import com.anher97.proyectoahsdm2e.service.AlquilerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Controlador encargado de manejar las peticiones relacionadas con los alquileres.
 * Proporciona métodos para realizar alquileres, obtener alquileres y obtener alquileres por usuario.
 * <p>
 * Todos los métodos de este controlador manejan excepciones y devuelven respuestas HTTP adecuadas.
 * </p>
 */
@RestController
@RequestMapping("/api/alquileres")
@Tag(name = "Alquileres", description = "Operaciones relacionadas con los alquileres")
public class AlquilerController {

    private final AlquilerService alquilerService;
    private UsuarioRepository usuarioRepository;

    @Autowired
    public AlquilerController(AlquilerService alquilerService, UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
        this.alquilerService = alquilerService;
    }

    /**
     * Realiza un alquiler para un usuario específico con un camión y un rango de fechas.
     * <p>
     * Este método recibe los parámetros necesarios para realizar un alquiler, incluyendo las fechas
     * de inicio y fin. Si los datos son válidos, el alquiler se registra en el sistema.
     * </p>
     *
     * @param apodoUsuario El apodo del usuario que realiza el alquiler.
     * @param camionId     El ID del camión que se alquila.
     * @param fechaInicio  La fecha de inicio del alquiler en formato ISO (yyyy-MM-dd).
     * @param fechaFin     La fecha de fin del alquiler en formato ISO (yyyy-MM-dd).
     * @return {@link ResponseEntity} con el alquiler realizado o un código de error si ocurre alguna excepción.
     */
    @PostMapping("/realizar")
    @Operation(
            summary = "Realizar un alquiler",
            description = "Permite realizar un alquiler para un usuario con un camión en un rango de fechas.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Alquiler realizado con éxito"),
                    @ApiResponse(responseCode = "400", description = "Solicitud incorrecta, por ejemplo, usuario o camión no encontrado")
            }
    )
    public ResponseEntity<Alquiler> realizarAlquiler(
            @RequestParam @Parameter(description = "Apodo del usuario que realiza el alquiler") String apodoUsuario,
            @RequestParam @Parameter(description = "ID del camión a alquilar") int camionId,
            @RequestParam @Parameter(description = "Fecha de inicio del alquiler (yyyy-MM-dd)") String fechaInicio,
            @RequestParam @Parameter(description = "Fecha de fin del alquiler (yyyy-MM-dd)") String fechaFin) {

        // Convertir las fechas de String a LocalDate
        LocalDate fechaInicioDate = LocalDate.parse(fechaInicio);
        LocalDate fechaFinDate = LocalDate.parse(fechaFin);

        Optional<Usuario> usuarioOpt = usuarioRepository.findByApodo(apodoUsuario);
        if (usuarioOpt.isEmpty()) {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
        Usuario usuario = usuarioOpt.get();
        try {
            // Llamar al servicio para realizar el alquiler
            Alquiler alquiler = alquilerService.realizarAlquiler(usuario.getIdUsuario(), camionId, fechaInicioDate, fechaFinDate);
            return new ResponseEntity<>(alquiler, HttpStatus.CREATED);
        } catch (IllegalArgumentException | IllegalStateException e) {
            // Manejar excepciones, como usuario o camión no encontrado, o camión no disponible
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Obtiene los detalles de un alquiler por su ID.
     * <p>
     * Este método devuelve la información de un alquiler existente dado su identificador.
     * Si el alquiler no se encuentra, devuelve un código de error 404.
     * </p>
     *
     * @param alquilerId El ID del alquiler que se desea obtener.
     * @return {@link ResponseEntity} con los detalles del alquiler o un error si no se encuentra.
     */
    @GetMapping("/{alquilerId}")
    @Operation(
            summary = "Obtener alquiler por ID",
            description = "Este método permite obtener los detalles de un alquiler usando su ID.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Alquiler encontrado"),
                    @ApiResponse(responseCode = "404", description = "Alquiler no encontrado")
            }
    )
    public ResponseEntity<Alquiler> obtenerAlquiler(@PathVariable @Parameter(description = "ID del alquiler") int alquilerId) {
        try {
            Alquiler alquiler = alquilerService.obtenerAlquiler(alquilerId);
            return new ResponseEntity<>(alquiler, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            // Si no se encuentra el alquiler
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Obtiene todos los alquileres realizados por un usuario específico.
     * <p>
     * Este método devuelve todos los alquileres hechos por un usuario, identificados por su ID.
     * Si el usuario no tiene alquileres o no existe, se devuelve un error 404.
     * </p>
     *
     * @param usuarioId El ID del usuario para el que se quieren obtener los alquileres.
     * @return {@link ResponseEntity} con la lista de alquileres del usuario o un error si no se encuentran.
     */
    @GetMapping("/usuario/{usuarioId}")
    @Operation(
            summary = "Obtener alquileres por usuario",
            description = "Este método permite obtener todos los alquileres realizados por un usuario.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Alquileres encontrados"),
                    @ApiResponse(responseCode = "404", description = "Usuario no encontrado o sin alquileres")
            }
    )
    public ResponseEntity<List<Alquiler>> obtenerAlquileresPorUsuario(@PathVariable @Parameter(description = "ID del usuario") int usuarioId) {
        try {
            List<Alquiler> alquileres = alquilerService.obtenerAlquileresPorUsuario(usuarioId);
            return new ResponseEntity<>(alquileres, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            // Si no se encuentra el usuario
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Obtiene todos los alquileres realizados para un camión.
     * <p>
     * Este método devuelve todos los alquileres hechos para un camión, identificados por su ID.
     * Si el ListaCamiones no tiene alquileres o no existe, se devuelve un error 404.
     * </p>
     *
     * @param camionId El ID del ListaCamiones para el que se quieren obtener los alquileres
     * @return {@link ResponseEntity} con la lista de alquileres del ListaCamiones o un error si no se encuentran
     */
    @GetMapping("/camion/{camionId}")
    @Operation(
            summary = "Obtener alquileres por ListaCamiones",
            description = "Este método permite obtener todos los alquileres realizados para un ListaCamiones.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Alquileres encontrados"),
                    @ApiResponse(responseCode = "404", description = "Camion no encontrado o sin alquileres")
            }
    )
    public ResponseEntity<List<Alquiler>> obtenerAlquileresPorCamion(@PathVariable @Parameter(description = "ID del ListaCamiones") int camionId) {
        try {
            List<Alquiler> alquileres = alquilerService.obtenerAlquileresPorCamion(camionId);
            return new ResponseEntity<>(alquileres, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            // Si no se encuentra el ListaCamiones
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Cambia el estado de un alquiler.
     * <p>
     * Este método permite actualizar el estado de un alquiler (por ejemplo, "EN_PROCESO", "FINALIZADO").
     * Si el estado es inválido o el alquiler no se encuentra, se devuelve un error 400.
     * </p>
     *
     * @return {@link ResponseEntity} con el alquiler actualizado o un error si el estado es inválido.
     */
    @PutMapping("/{idAlquiler}/estado")
    @Operation(
            summary = "Cambiar estado del alquiler",
            description = "Este método permite cambiar el estado de un alquiler en el sistema.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Estado del alquiler actualizado"),
                    @ApiResponse(responseCode = "400", description = "Estado inválido o alquiler no encontrado")
            }
    )
    public ResponseEntity<?> cambiarEstado(
            @PathVariable int idAlquiler,
            @RequestBody CambioEstadoAlquilerDTO cambioEstadoDTO) {
        try {
            alquilerService.cambiarEstadoAlquiler(idAlquiler, cambioEstadoDTO.getNuevoEstado());
            return ResponseEntity.ok("Estado del alquiler actualizado correctamente");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        }
    }


    @GetMapping("/all")
    @Operation(
            summary = "Obtener todos los alquileres",
            description = "Devuelve la lista completa de alquileres realizados.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Lista de alquileres obtenida con éxito")
            }
    )
    public ResponseEntity<List<AlquilerListDTO>> obtenerAlquileres() {
        List<AlquilerListDTO> lista = alquilerService.listarAlquileres();
        return ResponseEntity.ok(lista);
    }

}
