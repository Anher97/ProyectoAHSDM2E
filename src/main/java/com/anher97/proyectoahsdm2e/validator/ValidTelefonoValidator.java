package com.anher97.proyectoahsdm2e.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class ValidTelefonoValidator implements ConstraintValidator<ValidTelefono, String> {

    private static final Pattern TELEFONO_PATTERN = Pattern.compile("^\\+?[0-9\\s\\-\\(\\)]{7,15}$");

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
