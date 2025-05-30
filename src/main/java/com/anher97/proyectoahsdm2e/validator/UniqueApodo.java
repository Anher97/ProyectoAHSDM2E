package com.anher97.proyectoahsdm2e.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Anotación personalizada para validar que un campo de tipo String, que representa un apodo,
 * sea único en el sistema.
 * <p>
 * Esta restricción se aplica sobre campos y está respaldada por el validador {@link UniqueApodoValidator}.
 * </p>
 * <p>
 * Permite configurar el mensaje de error, los grupos de validación y la carga útil asociada.
 * </p>
 */
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = UniqueApodoValidator.class)
@Documented
public @interface UniqueApodo {
    /**
     * Mensaje que se mostrará cuando el apodo no sea único.
     *
     * @return el mensaje por defecto o personalizado de validación.
     */
    String message() default "{usuario.apodo.unique}";

    /**
     * Los grupos a los que pertenece esta restricción de validación.
     *
     * @return los grupos de validación.
     */
    Class<?>[] groups() default {};

    /**
     * Carga útil para asociar metadata adicional con la restricción de validación.
     *
     * @return la clase que extiende {@link Payload}.
     */
    Class<? extends Payload>[] payload() default {};
}
