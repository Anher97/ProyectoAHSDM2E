package com.anher97.proyectoahsdm2e.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Anotación personalizada para validar que un campo de tipo String cumple con los requisitos
 * de una contraseña fuerte.
 * <p>
 * Esta anotación se puede aplicar sobre campos y está respaldada por el validador {@link StrongPasswordValidator}.
 * </p>
 * <p>
 * Permite configurar el mensaje de error, los grupos de validación y la carga útil asociada.
 * </p>
 */
@Target({ ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = StrongPasswordValidator.class)
@Documented
public @interface StrongPassword {
    /**
     * Mensaje de error que se muestra cuando la contraseña no cumple los requisitos.
     *
     * @return el mensaje por defecto o personalizado de validación.
     */
    String message() default "{usuario.password.weak}";

    /**
     * Los grupos a los que pertenece esta restricción de validación.
     *
     * @return los grupos de validación.
     */
    Class<?>[] groups() default {};

    /**
     * Carga útil que puede ser utilizada por clientes de la validación para asociar información
     * metadata con la restricción.
     *
     * @return la clase que extiende Payload.
     */
    Class<? extends Payload>[] payload() default {};
}
