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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Controlador REST para gestionar las operaciones relacionadas con los alquileres.
 * <p>
 * Proporciona endpoints para realizar alquileres, obtener alquileres por diferentes criterios,
 * así como para cambiar el estado de un alquiler.
 * </p>
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/api/alquileres")
@Tag(name = "Alquileres", description = "Operaciones relacionadas con los alquileres")
public class AlquilerController {

    private static final Logger logger = LoggerFactory.getLogger(AlquilerController.class);


    private final AlquilerService alquilerService;
    private final UsuarioRepository usuarioRepository;

    /**
     * Constructor para inyección de dependencias.
     *
     * @param alquilerService    Servicio de gestión de alquileres.
     * @param usuarioRepository  Repositorio para acceder a datos de usuarios.
     */
    @Autowired
    public AlquilerController(AlquilerService alquilerService, UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
        this.alquilerService = alquilerService;
    }

    /**
     * Endpoint para realizar un alquiler.
     *
     * @param apodoUsuario Apodo del usuario que realiza el alquiler.
     * @param camionId     ID del camión a alquilar.
     * @param fechaInicio  Fecha de inicio del alquiler en formato yyyy-MM-dd.
     * @param fechaFin     Fecha de fin del alquiler en formato yyyy-MM-dd.
     * @return ResponseEntity con el alquiler creado y código HTTP 201 en caso de éxito,
     *         404 si el usuario no existe, o 400 si hay error en la solicitud.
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

        logger.info("Intentando realizar alquiler para usuario '{}' con camión {} desde {} hasta {}", apodoUsuario, camionId, fechaInicio, fechaFin);

        LocalDate fechaInicioDate = LocalDate.parse(fechaInicio);
        LocalDate fechaFinDate = LocalDate.parse(fechaFin);

        Optional<Usuario> usuarioOpt = usuarioRepository.findByApodo(apodoUsuario);
        if (usuarioOpt.isEmpty()) {
            logger.warn("Usuario con apodo '{}' no encontrado", apodoUsuario);
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }

        Usuario usuario = usuarioOpt.get();

        try {
            Alquiler alquiler = alquilerService.realizarAlquiler(usuario.getIdUsuario(), camionId, fechaInicioDate, fechaFinDate);
            logger.info("Alquiler realizado correctamente: idAlquiler={}", alquiler.getIdAlquiler());
            return new ResponseEntity<>(alquiler, HttpStatus.CREATED);
        } catch (IllegalArgumentException | IllegalStateException e) {
            logger.error("Error al realizar alquiler: {}", e.getMessage());
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Obtiene un alquiler por su ID.
     *
     * @param alquilerId ID del alquiler.
     * @return ResponseEntity con el alquiler encontrado y código HTTP 200,
     *         o 404 si no se encuentra el alquiler.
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
        logger.info("Solicitando alquiler con ID {}", alquilerId);
        try {
            Alquiler alquiler = alquilerService.obtenerAlquiler(alquilerId);
            logger.info("Alquiler encontrado: idAlquiler={}", alquilerId);
            return new ResponseEntity<>(alquiler, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            logger.warn("Alquiler con ID {} no encontrado", alquilerId);
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Obtiene la lista de alquileres realizados por un usuario.
     *
     * @param usuarioId ID del usuario.
     * @return ResponseEntity con la lista de alquileres y código HTTP 200,
     *         o 404 si el usuario no existe o no tiene alquileres.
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
        logger.info("Solicitando alquileres para usuario con ID {}", usuarioId);
        try {
            List<Alquiler> alquileres = alquilerService.obtenerAlquileresPorUsuario(usuarioId);
            logger.info("Se encontraron {} alquiler(es) para usuario {}", alquileres.size(), usuarioId);
            return new ResponseEntity<>(alquileres, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            logger.warn("Usuario con ID {} no encontrado o sin alquileres", usuarioId);
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Obtiene la lista de alquileres para un camión específico.
     *
     * @param camionId ID del camión.
     * @return ResponseEntity con la lista de alquileres y código HTTP 200,
     *         o 404 si el camión no existe o no tiene alquileres.
     */
    @GetMapping("/camion/{camionId}")
    @Operation(
            summary = "Obtener alquileres por camión",
            description = "Este método permite obtener todos los alquileres realizados para un camión.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Alquileres encontrados"),
                    @ApiResponse(responseCode = "404", description = "Camión no encontrado o sin alquileres")
            }
    )
    public ResponseEntity<List<Alquiler>> obtenerAlquileresPorCamion(@PathVariable @Parameter(description = "ID del camión") int camionId) {
        logger.info("Solicitando alquileres para camión con ID {}", camionId);
        try {
            List<Alquiler> alquileres = alquilerService.obtenerAlquileresPorCamion(camionId);
            logger.info("Se encontraron {} alquiler(es) para camión {}", alquileres.size(), camionId);
            return new ResponseEntity<>(alquileres, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            logger.warn("Camión con ID {} no encontrado o sin alquileres", camionId);
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Cambia el estado de un alquiler existente.
     *
     * @param idAlquiler      ID del alquiler a modificar.
     * @param cambioEstadoDTO DTO que contiene el nuevo estado del alquiler.
     * @return ResponseEntity con mensaje de éxito y código HTTP 200,
     *         o error con código HTTP 400 si el estado es inválido o el alquiler no existe.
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
        logger.info("Intentando cambiar estado del alquiler {} a '{}'", idAlquiler, cambioEstadoDTO.getNuevoEstado());
        try {
            alquilerService.cambiarEstadoAlquiler(idAlquiler, cambioEstadoDTO.getNuevoEstado());
            logger.info("Estado del alquiler {} actualizado correctamente", idAlquiler);
            return ResponseEntity.ok("Estado del alquiler actualizado correctamente");
        } catch (IllegalArgumentException e) {
            logger.error("Error al cambiar estado del alquiler {}: {}", idAlquiler, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Obtiene la lista completa de todos los alquileres.
     *
     * @return ResponseEntity con la lista de alquileres y código HTTP 200.
     */
    @GetMapping("/all")
    @Operation(
            summary = "Obtener todos los alquileres",
            description = "Devuelve la lista completa de alquileres realizados.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Lista de alquileres obtenida con éxito")
            }
    )
    public ResponseEntity<List<AlquilerListDTO>> obtenerAlquileres() {
        logger.info("Solicitando lista completa de alquileres");
        List<AlquilerListDTO> lista = alquilerService.listarAlquileres();
        logger.info("Lista completa de alquileres obtenida con {} registros", lista.size());
        return ResponseEntity.ok(lista);
    }

}
