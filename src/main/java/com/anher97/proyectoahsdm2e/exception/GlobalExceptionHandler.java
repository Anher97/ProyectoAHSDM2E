package com.anher97.proyectoahsdm2e.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.dao.OptimisticLockingFailureException;

/**
 * Esta clase maneja las excepciones globales para la aplicación.
 * Utiliza la anotación {@link ControllerAdvice} para capturar y manejar excepciones
 * que ocurren durante la ejecución de la aplicación.
 * <p>
 * En este caso, se maneja específicamente la excepción {@link OptimisticLockingFailureException},
 * que se lanza cuando se produce un conflicto de actualización optimista durante la persistencia de datos.
 * </p>
 * <p>
 * Se ha cambiado el código de error de respuesta de 500 (Error interno del servidor) a 400 (Solicitud incorrecta)
 * porque el error no está relacionado con un problema en el servidor, sino con un conflicto en los datos debido
 * a una actualización concurrente. El código 400 es más adecuado para este tipo de error, ya que indica que
 * el cliente ha enviado una solicitud válida pero con un conflicto en los datos que impide su procesamiento.
 * </p>
 *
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
    @ResponseStatus(HttpStatus.BAD_REQUEST) // Código de estado 400 para un conflicto de actualización optimista
    public ResponseEntity<String> handleOptimisticLockingFailure(OptimisticLockingFailureException ex) {
        // Personaliza el mensaje aquí
        String message = "No se pudo procesar la solicitud debido a un conflicto de actualización. Intenta de nuevo.";
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(message);
    }

    // Aquí puedes agregar otros manejadores de excepciones si es necesario
}
