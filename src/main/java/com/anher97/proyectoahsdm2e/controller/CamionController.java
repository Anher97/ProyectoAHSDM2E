package com.anher97.proyectoahsdm2e.controller;

import com.anher97.proyectoahsdm2e.entity.Camion;
import com.anher97.proyectoahsdm2e.service.CamionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controlador encargado de manejar las peticiones relacionadas con los camiones.
 * Proporciona métodos para obtener camiones, crear camiones, eliminar camiones y actualizar disponibilidad.
 * <p>
 * Todos los métodos manejan excepciones y devuelven respuestas HTTP adecuadas.
 * </p>
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/api/camiones")
@Tag(name = "Camiones", description = "Operaciones relacionadas con los camiones")
public class CamionController {

    private static final Logger logger = LoggerFactory.getLogger(CamionController.class);


    private final CamionService camionService;

    @Autowired
    public CamionController(CamionService camionService) {
        this.camionService = camionService;
    }

    /**
     * Obtiene los detalles de un camión por su ID.
     *
     * @param id El ID del camión que se desea obtener.
     * @return {@link ResponseEntity} con los detalles del camión o error 404 si no se encuentra.
     */
    @GetMapping("/{id}")
    @Operation(
            summary = "Obtener camión por ID",
            description = "Permite obtener los detalles de un camión usando su ID.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Camión encontrado"),
                    @ApiResponse(responseCode = "404", description = "Camión no encontrado")
            }
    )
    public ResponseEntity<Camion> getCamionById(
            @PathVariable @Parameter(description = "ID del camión") int id) {
        logger.info("Solicitud para obtener camión con ID {}", id);
        Camion camion = camionService.getCamionById(id);
        if (camion == null) {
            logger.warn("Camión con ID {} no encontrado", id);
            return ResponseEntity.notFound().build();
        }
        logger.info("Camión con ID {} encontrado", id);
        return ResponseEntity.ok(camion);
    }

    /**
     * Crea un nuevo camión en el sistema.
     *
     * @param camion El objeto `Camion` que se desea crear.
     * @return {@link ResponseEntity} con el camión creado o error 400 si la solicitud es inválida.
     */
    @PostMapping("/crear")
    @Operation(
            summary = "Crear un camión",
            description = "Permite crear un nuevo camión en el sistema.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Camión creado con éxito"),
                    @ApiResponse(responseCode = "400", description = "Solicitud incorrecta")
            }
    )
    public ResponseEntity<?> createCamion(@RequestBody Camion camion) {
        logger.info("Intento de creación de camión: marca='{}', modelo='{}'", camion.getMarca(), camion.getModelo());
        try {
            Camion nuevoCamion = camionService.saveCamion(camion);
            logger.info("Camión creado con ID {}", nuevoCamion.getIdCamion());
            return ResponseEntity.status(201).body(nuevoCamion);
        } catch (IllegalArgumentException e) {
            logger.error("Error al crear camión: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Obtiene una lista de todos los camiones en el sistema.
     *
     * @return {@link ResponseEntity} con la lista de todos los camiones.
     */
    @GetMapping
    @Operation(
            summary = "Obtener todos los camiones",
            description = "Este método permite obtener la lista completa de camiones disponibles en el sistema.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Lista de camiones obtenida"),
                    @ApiResponse(responseCode = "204", description = "No hay camiones disponibles")
            }
    )
    public ResponseEntity<Iterable<Camion>> getAllCamiones() {
        logger.info("Solicitud para obtener todos los camiones");
        Iterable<Camion> camiones = camionService.getAllCamiones();
        return ResponseEntity.ok(camiones);
    }

    /**
     * Elimina un camión por su ID.
     *
     * @param id El ID del camión que se desea eliminar.
     * @return {@link ResponseEntity} con mensaje de confirmación o error si no se encuentra.
     */
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar camión por ID",
            description = "Permite eliminar un camión del sistema dado su ID.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Camión eliminado o ya estaba eliminado"),
                    @ApiResponse(responseCode = "404", description = "Camión no encontrado")
            }
    )
    public ResponseEntity<Map<String, String>> deleteCamion(
            @PathVariable @Parameter(description = "ID del camión a eliminar") int id) {
        logger.info("Intento de eliminación de camión con ID {}", id);
        String mensaje = camionService.deleteCamion(id);
        logger.info("Resultado eliminación camión ID {}: {}", id, mensaje);
        return ResponseEntity.ok(Map.of("message", mensaje));
    }

    /**
     * Obtiene un camión filtrando por marca y modelo.
     *
     * @param marca  Marca del camión.
     * @param modelo Modelo del camión.
     * @return {@link ResponseEntity} con el camión o error 404 si no se encuentra.
     */
    @GetMapping("/marca-modelo")
    @Operation(
            summary = "Obtener camión por marca y modelo",
            description = "Devuelve un camión que coincide con la marca y el modelo especificados.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Camión encontrado",
                            content = @Content(schema = @Schema(implementation = Camion.class))),
                    @ApiResponse(responseCode = "404", description = "Camión no encontrado",
                            content = @Content)
            }
    )
    public ResponseEntity<Camion> getByMarcaYModelo(
            @Parameter(description = "Marca del camión", example = "Volvo", required = true)
            @RequestParam String marca,

            @Parameter(description = "Modelo del camión", example = "FH16", required = true)
            @RequestParam String modelo) {

        logger.info("Solicitud para obtener camión con marca '{}' y modelo '{}'", marca, modelo);
        Camion camion = camionService.getCamionByMarcaYModelo(marca, modelo);
        if (camion == null) {
            logger.warn("Camión con marca '{}' y modelo '{}' no encontrado", marca, modelo);
            return ResponseEntity.notFound().build();
        }
        logger.info("Camión con marca '{}' y modelo '{}' encontrado", marca, modelo);
        return ResponseEntity.ok(camion);
    }


    /**
     * Actualiza la disponibilidad de un camión dado su ID.
     *
     * @param id   ID del camión.
     * @param body Mapa con el nuevo estado de disponibilidad (clave "disponibilidad").
     * @return {@link ResponseEntity} con mensaje de éxito o error.
     */
    @PutMapping("/{id}/disponibilidad")
    @Operation(
            summary = "Actualizar disponibilidad del camión",
            description = "Permite actualizar la disponibilidad de un camión por ID.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Disponibilidad actualizada"),
                    @ApiResponse(responseCode = "404", description = "Camión no encontrado")
            }
    )
    public ResponseEntity<?> actualizarDisponibilidad(
            @PathVariable int id,
            @RequestBody Map<String, Boolean> body) {

        logger.info("Solicitud para actualizar disponibilidad del camión ID {}", id);

        if (!body.containsKey("disponibilidad")) {
            logger.warn("Falta campo 'disponibilidad' en la solicitud para camión ID {}", id);
            return ResponseEntity.badRequest().body(Map.of("error", "Falta campo 'disponibilidad'"));
        }

        try {
            camionService.actualizarDisponibilidadCamion(id, body.get("disponibilidad"));
            logger.info("Disponibilidad actualizada correctamente para camión ID {}", id);
            return ResponseEntity.ok(Map.of("message", "Disponibilidad actualizada"));
        } catch (IllegalArgumentException e) {
            logger.error("Error al actualizar disponibilidad camión ID {}: {}", id, e.getMessage());
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        }
    }
}
