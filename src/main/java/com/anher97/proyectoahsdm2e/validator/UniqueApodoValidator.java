package com.anher97.proyectoahsdm2e.validator;

import com.anher97.proyectoahsdm2e.repository.UsuarioRepository;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class UniqueApodoValidator implements ConstraintValidator<UniqueApodo, String> {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public boolean isValid(String apodo, ConstraintValidatorContext context) {
        System.out.println("Validando apodo único" + apodo);
        if (apodo == null || apodo.isBlank()) return true;

        return usuarioRepository.findAllByApodoAndBorradoFalse(apodo).isEmpty();
    }
}

