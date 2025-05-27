package com.anher97.proyectoahsdm2e.controller;

import com.anher97.proyectoahsdm2e.entity.Valoracion;
import com.anher97.proyectoahsdm2e.service.ValoracionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador encargado de manejar las peticiones relacionadas con las valoraciones de los camiones.
 * Proporciona métodos para crear valoraciones y obtener todas las valoraciones de un camión.
 * <p>
 * Todos los métodos de este controlador manejan excepciones y devuelven respuestas HTTP adecuadas.
 * </p>
 */
@RestController
@RequestMapping("/api/valoraciones")
@Tag(name = "Valoraciones", description = "Operaciones relacionadas con las valoraciones de los camiones")
public class ValoracionController {

    private final ValoracionService valoracionService;

    @Autowired
    public ValoracionController(ValoracionService valoracionService) {
        this.valoracionService = valoracionService;
    }

    /**
     * Crea una nueva valoración para un camión.
     * <p>
     * Este método permite a un usuario crear una nueva valoración para un camión, incluyendo una puntuación
     * y un comentario. Si la valoración es válida, se devuelve con el estado HTTP 201 (creado).
     * </p>
     *
     * @param camionId El ID del camión que se está valorando.
     * @param usuarioId El ID del usuario que realiza la valoración.
     * @param comentario El comentario del usuario sobre el camión.
     * @param puntuacion La puntuación otorgada al camión (por ejemplo, de 1 a 5).
     * @return {@link ResponseEntity} con la nueva valoración creada o un error si no es válida.
     */
    @PostMapping
    @Operation(
            summary = "Crear una nueva valoración",
            description = "Permite a un usuario crear una valoración para un camión, incluyendo una puntuación y un comentario.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Valoración creada exitosamente"),
                    @ApiResponse(responseCode = "400", description = "Solicitud incorrecta o datos no válidos")
            }
    )
    public ResponseEntity<Valoracion> crearValoracion(
            @RequestParam @Parameter(description = "ID del camión que se va a valorar") int camionId,
            @RequestParam @Parameter(description = "ID del usuario que realiza la valoración") int usuarioId,
            @RequestParam @Parameter(description = "Comentario sobre el camión") String comentario,
            @RequestParam @Parameter(description = "Puntuación otorgada al camión (por ejemplo, de 1 a 5)") int puntuacion) {

        try {
            Valoracion nuevaValoracion = valoracionService.crearValoracion(camionId, usuarioId, comentario, puntuacion);
            return new ResponseEntity<>(nuevaValoracion, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Obtiene todas las valoraciones de un camión dado su ID.
     * <p>
     * Este método devuelve una lista de todas las valoraciones realizadas para un camión en particular.
     * Si no se encuentran valoraciones, devuelve un error 404.
     * </p>
     *
     * @param camionId El ID del camión para el cual se desean obtener las valoraciones.
     * @return {@link ResponseEntity} con una lista de valoraciones o un error si no se encuentran valoraciones.
     */
    @GetMapping("/camion/{camionId}")
    @Operation(
            summary = "Obtener todas las valoraciones de un camión",
            description = "Permite obtener todas las valoraciones realizadas para un camión dado su ID.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Valoraciones obtenidas correctamente"),
                    @ApiResponse(responseCode = "404", description = "No se encontraron valoraciones para este camión")
            }
    )
    public ResponseEntity<List<Valoracion>> obtenerValoracionesDeCamion(
            @PathVariable @Parameter(description = "ID del camión para obtener sus valoraciones") int camionId) {

        List<Valoracion> valoraciones = valoracionService.obtenerValoracionesDeCamion(camionId);
        if (valoraciones.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(valoraciones, HttpStatus.OK);
    }

    /**
     * Obtiene todas las valoraciones de un usuario dado su ID.
     * <p>
     * Este método devuelve una lista de todas las valoraciones realizadas por un usuario en particular.
     * Si no se encuentran valoraciones, devuelve un error 404.
     * </p>
     *
     * @param usuarioId El ID del usuario del cual se desean obtener las valoraciones.
     * @return {@link ResponseEntity} con una lista de valoraciones o un error si no se encuentran valoraciones.
     */
    @GetMapping("/usuario/{usuarioId}")
    @Operation(
            summary = "Obtener todas las valoraciones de un usuario",
            description = "Permite obtener todas las valoraciones realizadas por un usuario dado su ID.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Valoraciones obtenidas correctamente"),
                    @ApiResponse(responseCode = "404", description = "No se encontraron valoraciones de este usuario")
            }
    )
    public ResponseEntity<List<Valoracion>> obtenerValoracionesDeUsuario(
            @PathVariable @Parameter(description = "ID del usuario para obtener sus valoraciones") int usuarioId) {

        List<Valoracion> valoraciones = valoracionService.obtenerValoracionesDeUsuario(usuarioId);
        if (valoraciones.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(valoraciones, HttpStatus.OK);
    }

    @PostMapping("/por-nombre")
    @Operation(
            summary = "Crear una valoración usando marca, modelo y apodo",
            description = "Permite a un usuario crear una valoración identificando el camión por marca y modelo, y al usuario por su apodo.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Valoración creada exitosamente"),
                    @ApiResponse(responseCode = "400", description = "Datos inválidos o entidad no encontrada")
            }
    )
    public ResponseEntity<Valoracion> crearValoracionPorNombre(
            @RequestParam String marca,
            @RequestParam String modelo,
            @RequestParam String apodo,
            @RequestParam String comentario,
            @RequestParam int puntuacion) {
        try {
            Valoracion nuevaValoracion = valoracionService.crearValoracionPorNombre(marca, modelo, apodo, comentario, puntuacion);
            return new ResponseEntity<>(nuevaValoracion, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

}
