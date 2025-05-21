package com.anher97.proyectoahsdm2e.controller;

import com.anher97.proyectoahsdm2e.entity.Camion;
import com.anher97.proyectoahsdm2e.service.CamionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controlador encargado de manejar las peticiones relacionadas con los camiones.
 * Proporciona métodos para obtener camiones, crear camiones, eliminar camiones y obtener todos los camiones.
 * <p>
 * Todos los métodos de este controlador manejan excepciones y devuelven respuestas HTTP adecuadas.
 * </p>
 */
@RestController
@RequestMapping("/api/camiones")
@Tag(name = "Camiones", description = "Operaciones relacionadas con los camiones")
public class CamionController {

    private final CamionService camionService;

    @Autowired
    public CamionController(CamionService camionService) {
        this.camionService = camionService;
    }

    /**
     * Obtiene los detalles de un camión por su ID.
     * <p>
     * Este método devuelve la información de un camión existente dado su identificador.
     * Si el camión no se encuentra, devuelve un código de error 404.
     * </p>
     *
     * @param id El ID del camión que se desea obtener.
     * @return {@link ResponseEntity} con los detalles del camión o un error si no se encuentra.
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
        Camion camion = camionService.getCamionById(id);
        return camion != null ? ResponseEntity.ok(camion) : ResponseEntity.notFound().build();
    }

    /**
     * Crea un nuevo camión en el sistema.
     * <p>
     * Este método recibe un objeto `Camion` en el cuerpo de la solicitud y lo guarda en la base de datos.
     * Si la creación es exitosa, retorna el camión creado.
     * </p>
     *
     * @param camion El objeto `Camion` que se desea crear.
     * @return {@link ResponseEntity} con el camión creado o un error si la creación falla.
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
        try {
            Camion nuevoCamion = camionService.saveCamion(camion);
            return ResponseEntity.status(201).body(nuevoCamion);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }


    /**
     * Obtiene una lista de todos los camiones en el sistema.
     * <p>
     * Este método devuelve todos los camiones almacenados en el sistema.
     * </p>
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
        Iterable<Camion> camiones = camionService.getAllCamiones();
        return ResponseEntity.ok(camiones);
    }

    /**
     * Elimina un camión por su ID.
     * <p>
     * Este método elimina un camión del sistema dado su ID. Si el camión no se encuentra, devuelve un error 404.
     * </p>
     *
     * @param id El ID del camión que se desea eliminar.
     * @return {@link ResponseEntity} sin contenido si la eliminación es exitosa.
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
        String mensaje = camionService.deleteCamion(id);
        return ResponseEntity.ok(Map.of("message", mensaje));
    }

    @GetMapping("/marca-modelo")
    public ResponseEntity<Camion> getByMarcaYModelo(@RequestParam String marca, @RequestParam String modelo) {
        Camion camion = camionService.getCamionByMarcaYModelo(marca, modelo);
        return camion != null ? ResponseEntity.ok(camion) : ResponseEntity.notFound().build();
    }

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

        if (!body.containsKey("disponibilidad")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Falta campo 'disponibilidad'"));
        }

        try {
            camionService.actualizarDisponibilidadCamion(id, body.get("disponibilidad"));
            return ResponseEntity.ok(Map.of("message", "Disponibilidad actualizada"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        }
    }

}
