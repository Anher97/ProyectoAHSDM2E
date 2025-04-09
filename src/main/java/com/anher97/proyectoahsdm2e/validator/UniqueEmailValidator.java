package com.anher97.proyectoahsdm2e.validator;

import com.anher97.proyectoahsdm2e.repository.UsuarioRepository;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class UniqueEmailValidator implements ConstraintValidator<UniqueEmail, String> {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public boolean isValid(String email, ConstraintValidatorContext context) {
        System.out.println("Validando email único: " + email);
        if (email == null || email.isBlank()) return true;

        return usuarioRepository.findAllByEmailAndBorradoFalse(email).isEmpty();
    }
}

