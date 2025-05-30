package com.anher97.proyectoahsdm2e.validator;

import com.anher97.proyectoahsdm2e.repository.UsuarioRepository;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Validador personalizado para la anotación {@link UniqueApodo}.
 * <p>
 * Este validador comprueba que el apodo proporcionado no exista previamente en la base de datos,
 * considerando solo usuarios que no estén marcados como borrados (campo {@code borrado} en {@code false}).
 * </p>
 * <p>
 * Si el apodo es nulo o está vacío, se considera válido para delegar la validación a otras anotaciones como {@code @NotBlank}.
 * </p>
 */
@Component
public class UniqueApodoValidator implements ConstraintValidator<UniqueApodo, String> {

    @Autowired
    private UsuarioRepository usuarioRepository;

    /**
     * Valida si el apodo es único en la base de datos.
     *
     * @param apodo   el apodo a validar.
     * @param context contexto de validación que puede usarse para personalizar el mensaje.
     * @return {@code true} si el apodo no existe o es nulo/vacío (para delegar validación), {@code false} si ya existe.
     */
    @Override
    public boolean isValid(String apodo, ConstraintValidatorContext context) {
        System.out.println("Validando apodo único: " + apodo);
        if (apodo == null || apodo.isBlank()) {
            return true;
        }
        return usuarioRepository.findAllByApodoAndBorradoFalse(apodo).isEmpty();
    }
}
