package com.anher97.proyectoahsdm2e.exception;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.HashMap;
import java.util.Map;

/**
 * Esta clase maneja las excepciones globales para la aplicación.
 * Utiliza la anotación {@link ControllerAdvice} para capturar y manejar excepciones
 * que ocurren durante la ejecución de la aplicación.
 * <p>
 * En este caso, se maneja la excepción {@link AccessDeniedException} que se lanza cuando un usuario
 * intenta acceder a un recurso sin tener los permisos adecuados.
 * </p>
 * <p>
 * También se puede incluir la excepción {@link OptimisticLockingFailureException}, que se maneja para conflictos
 * de actualización optimista en la base de datos.
 * </p>
 * <p>
 * Si es necesario, pueden agregarse otros manejadores de excepciones para otros casos de error.
 * </p>
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Manejador de la excepción {@link OptimisticLockingFailureException}.
     * Esta excepción se lanza cuando hay un conflicto de actualización optimista.
     * <p>
     * El método maneja el conflicto y devuelve un mensaje personalizado junto con el
     * código de estado HTTP 400 (BAD_REQUEST), indicando que la solicitud no puede ser procesada
     * debido a un conflicto con los datos.
     * </p>
     *
     * @param ex La excepción {@link OptimisticLockingFailureException} que ha sido lanzada.
     * @return {@link ResponseEntity} con el código de estado HTTP 400 y un mensaje detallado.
     */
    @ExceptionHandler(OptimisticLockingFailureException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<Map<String, String>> handleOptimisticLockingFailure(OptimisticLockingFailureException ex) {
        String message = "No se pudo procesar la solicitud debido a un conflicto de actualización. Intenta de nuevo.";
        Map<String, String> response = Map.of("message", message);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

    @ExceptionHandler(RegistroBorradoException.class)
    @ResponseStatus(HttpStatus.GONE)
    public ResponseEntity<Map<String, String>> handleUsuarioBorrado(RegistroBorradoException ex) {
        Map<String, String> response = Map.of("error", ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.GONE)
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> {
            errores.put(error.getField(), error.getDefaultMessage());
        });
        return ResponseEntity.badRequest().body(errores);
    }


    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT) // o el código que tú veas mejor
    public ResponseEntity<Map<String, String>> handleIllegalStateException(IllegalStateException ex) {
        Map<String, String> response = Map.of("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<Map<String, String>> handleIllegalArgumentException(IllegalArgumentException ex) {
        Map<String, String> response = Map.of("message", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

}
