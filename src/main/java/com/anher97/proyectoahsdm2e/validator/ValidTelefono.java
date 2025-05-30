package com.anher97.proyectoahsdm2e.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Anotación personalizada para validar que un campo o parámetro contenga un número de teléfono válido.
 * <p>
 * Esta restricción puede aplicarse a campos, métodos, parámetros y otros tipos de anotaciones.
 * Está respaldada por el validador {@link ValidTelefonoValidator}.
 * </p>
 * <p>
 * Permite definir un mensaje de error personalizado, grupos de validación y carga útil asociada.
 * </p>
 */
@Documented
@Constraint(validatedBy = ValidTelefonoValidator.class)
@Target({ ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidTelefono {
    /**
     * Mensaje que se muestra cuando el formato del teléfono es inválido.
     *
     * @return el mensaje por defecto o personalizado de validación.
     */
    String message() default "Formato de teléfono inválido";

    /**
     * Los grupos a los que pertenece esta restricción de validación.
     *
     * @return los grupos de validación.
     */
    Class<?>[] groups() default {};

    /**
     * Carga útil para asociar metadatos adicionales con la restricción de validación.
     *
     * @return la clase que extiende {@link Payload}.
     */
    Class<? extends Payload>[] payload() default {};
}
