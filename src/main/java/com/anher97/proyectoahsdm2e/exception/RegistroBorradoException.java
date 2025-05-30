package com.anher97.proyectoahsdm2e.exception;

/**
 * Excepción personalizada que indica que un registro ha sido dado de baja o eliminado.
 * <p>
 * Esta excepción extiende {@link RuntimeException} y puede usarse para señalar
 * que un recurso o entidad ya no está disponible porque ha sido borrado lógicamente.
 * </p>
 */
public class RegistroBorradoException extends RuntimeException {

    /**
     * Construye una nueva excepción con un mensaje específico.
     *
     * @param mensaje El mensaje de error que describe la causa de la excepción.
     */
    public RegistroBorradoException(String mensaje) {
        super(mensaje);
    }
}
