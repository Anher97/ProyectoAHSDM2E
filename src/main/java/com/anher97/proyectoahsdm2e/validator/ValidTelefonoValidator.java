package com.anher97.proyectoahsdm2e.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/**
 * Validador personalizado para la anotación {@link ValidTelefono}.
 * <p>
 * Este validador verifica que un número de teléfono cumpla con ciertos criterios:
 * </p>
 * <ul>
 *     <li>No puede estar vacío ni nulo.</li>
 *     <li>Debe contener entre 7 y 15 dígitos.</li>
 *     <li>Debe respetar un formato válido que puede incluir un prefijo '+' opcional, dígitos, espacios, guiones y paréntesis.</li>
 * </ul>
 * <p>
 * Si la validación falla, se proporcionan mensajes personalizados según la causa de la falla.
 * </p>
 */
public class ValidTelefonoValidator implements ConstraintValidator<ValidTelefono, String> {

    private static final Pattern TELEFONO_PATTERN = Pattern.compile("^\\+?[0-9\\s\\-\\(\\)]{7,15}$");

    /**
     * Valida el formato y contenido del número de teléfono.
     *
     * @param value   El número de teléfono a validar.
     * @param context Contexto de validación que permite configurar mensajes personalizados.
     * @return {@code true} si el número de teléfono es válido según las reglas definidas; {@code false} en caso contrario.
     */
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.trim().isEmpty()) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("El teléfono no puede estar vacío").addConstraintViolation();
            return false;
        }

        String trimmed = value.trim();

        // Validar cantidad mínima de dígitos
        long digitos = trimmed.chars().filter(Character::isDigit).count();
        if (digitos < 7) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("El teléfono debe tener al menos 7 dígitos").addConstraintViolation();
            return false;
        }

        // Validar cantidad máxima de dígitos
        if (digitos > 15) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("El teléfono no debe tener más de 15 dígitos").addConstraintViolation();
            return false;
        }

        // Validar formato con regex (caracteres permitidos y longitud total)
        if (!TELEFONO_PATTERN.matcher(trimmed).matches()) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("El teléfono tiene un formato inválido").addConstraintViolation();
            return false;
        }

        return true;
    }
}
