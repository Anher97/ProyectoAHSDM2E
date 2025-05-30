package com.anher97.proyectoahsdm2e.exception;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.HashMap;
import java.util.Map;

/**
 * Manejador global de excepciones para la aplicación.
 * <p>
 * Utiliza la anotación {@link ControllerAdvice} para interceptar y manejar
 * excepciones lanzadas durante la ejecución de los controladores.
 * </p>
 * <p>
 * Proporciona respuestas estandarizadas en formato JSON para diferentes tipos
 * de excepciones comunes, mejorando la consistencia y claridad en los errores.
 * </p>
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Maneja la excepción {@link OptimisticLockingFailureException} que se lanza
     * cuando ocurre un conflicto en la actualización optimista en la base de datos.
     * <p>
     * Responde con un estado HTTP 400 (BAD_REQUEST) y un mensaje explicativo
     * indicando que hubo un conflicto y que se debe intentar la operación nuevamente.
     * </p>
     *
     * @param ex La excepción de bloqueo optimista.
     * @return Un {@link ResponseEntity} con el mensaje de error y código 400.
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

    /**
     * Maneja la excepción personalizada {@link RegistroBorradoException} que indica
     * que un registro ha sido dado de baja o eliminado.
     * <p>
     * Responde con un estado HTTP 410 (GONE) y el mensaje de error de la excepción.
     * </p>
     *
     * @param ex La excepción personalizada para registros borrados.
     * @return Un {@link ResponseEntity} con el mensaje de error y código 410.
     */
    @ExceptionHandler(RegistroBorradoException.class)
    @ResponseStatus(HttpStatus.GONE)
    public ResponseEntity<Map<String, String>> handleUsuarioBorrado(RegistroBorradoException ex) {
        Map<String, String> response = Map.of("error", ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.GONE)
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

    /**
     * Maneja errores de validación de argumentos cuando los datos de entrada
     * no cumplen con las restricciones definidas (por ejemplo, anotaciones
     * {@code @Valid}).
     * <p>
     * Devuelve un mapa con los campos y sus respectivos mensajes de error,
     * con un código HTTP 400 (BAD_REQUEST).
     * </p>
     *
     * @param ex La excepción que contiene los detalles de validación.
     * @return Un {@link ResponseEntity} con los errores de validación y código 400.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> errores.put(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.badRequest().body(errores);
    }

    /**
     * Maneja excepciones de estado ilegal {@link IllegalStateException},
     * devolviendo un mensaje descriptivo con el código HTTP 409 (CONFLICT).
     *
     * @param ex La excepción lanzada.
     * @return Un {@link ResponseEntity} con el mensaje de error y código 409.
     */
    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ResponseEntity<Map<String, String>> handleIllegalStateException(IllegalStateException ex) {
        Map<String, String> response = Map.of("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    /**
     * Maneja excepciones de argumento ilegal {@link IllegalArgumentException},
     * típicamente usadas para validar argumentos o parámetros de entrada,
     * devolviendo el mensaje con estado HTTP 400 (BAD_REQUEST).
     *
     * @param ex La excepción lanzada.
     * @return Un {@link ResponseEntity} con el mensaje de error y código 400.
     */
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
