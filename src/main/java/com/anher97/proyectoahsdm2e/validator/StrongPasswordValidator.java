package com.anher97.proyectoahsdm2e.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.stereotype.Component;

/**
 * Validador personalizado para la anotación {@link StrongPassword}.
 * <p>
 * Este validador verifica que una contraseña cumpla con un patrón de fortaleza que incluye:
 * <ul>
 *   <li>Al menos una letra minúscula</li>
 *   <li>Al menos una letra mayúscula</li>
 *   <li>Al menos un dígito</li>
 *   <li>Al menos un carácter especial</li>
 *   <li>Longitud mínima de 8 caracteres</li>
 * </ul>
 * </p>
 * <p>
 * Si la contraseña es nula o vacía, se considera válida para delegar esa validación a otras anotaciones como {@code @NotBlank}.
 * </p>
 */
@Component
public class StrongPasswordValidator implements ConstraintValidator<StrongPassword, String> {

    private static final String PASSWORD_PATTERN =
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9])[A-Za-z\\d[^A-Za-z0-9]]{8,}$";

    /**
     * Valida si la contraseña cumple con el patrón de fortaleza definido.
     *
     * @param password la contraseña a validar.
     * @param context contexto de validación que puede usarse para personalizar el mensaje.
     * @return {@code true} si la contraseña es válida o nula/vacía (para delegar validación), {@code false} en caso contrario.
     */
    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        if (password == null || password.trim().isEmpty()) {
            return true; // Deja que @NotBlank se encargue
        }
        return password.matches(PASSWORD_PATTERN);
    }
}
