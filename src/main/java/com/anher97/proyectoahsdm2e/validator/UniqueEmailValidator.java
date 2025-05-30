package com.anher97.proyectoahsdm2e.validator;

import com.anher97.proyectoahsdm2e.repository.UsuarioRepository;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Validador personalizado para la anotación {@link UniqueEmail}.
 * <p>
 * Este validador verifica que el email proporcionado no exista previamente en la base de datos,
 * considerando únicamente usuarios que no estén marcados como borrados (campo {@code borrado} en {@code false}).
 * </p>
 * <p>
 * Si el email es nulo o está vacío, se considera válido para que otras anotaciones como {@code @NotBlank} puedan validar.
 * </p>
 */
@Component
public class UniqueEmailValidator implements ConstraintValidator<UniqueEmail, String> {

    @Autowired
    private UsuarioRepository usuarioRepository;

    /**
     * Valida si el email es único en la base de datos.
     *
     * @param email   el email a validar.
     * @param context contexto de validación que puede usarse para personalizar el mensaje.
     * @return {@code true} si el email no existe o es nulo/vacío (para delegar validación), {@code false} si ya existe.
     */
    @Override
    public boolean isValid(String email, ConstraintValidatorContext context) {
        System.out.println("Validando email único: " + email);
        if (email == null || email.isBlank()) {
            return true;
        }
        return usuarioRepository.findAllByEmailAndBorradoFalse(email).isEmpty();
    }
}
