package com.anher97.proyectoahsdm2e.controller;

import com.anher97.proyectoahsdm2e.service.UsuarioServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador para validar datos de usuario como apodo y email.
 * Proporciona endpoints para verificar si un apodo o email ya están en uso.
 */
@RestController
@RequestMapping("/api/usuarios/validar")
public class ValidacionUsuarioController {

    private static final Logger logger = LoggerFactory.getLogger(ValidacionUsuarioController.class);

    @Autowired
    private UsuarioServiceImpl usuarioService;

    /**
     * Valida si un apodo ya está registrado en el sistema.
     *
     * @param apodo Apodo a validar.
     * @return ResponseEntity con mensaje de validación y estado HTTP correspondiente.
     */
    @GetMapping("/apodo")
    public ResponseEntity<String> validarApodo(@RequestParam String apodo) {
        logger.info("Validando apodo: {}", apodo);
        boolean existe = usuarioService.existePorApodo(apodo);
        if (existe) {
            logger.warn("Apodo ya en uso: {}", apodo);
            return ResponseEntity.badRequest().body("⚠️ Apodo ya está en uso");
        }
        logger.info("Apodo válido: {}", apodo);
        return ResponseEntity.ok("✅ Apodo válido");
    }

    /**
     * Valida si un email ya está registrado en el sistema.
     *
     * @param email Email a validar.
     * @return ResponseEntity con mensaje de validación y estado HTTP correspondiente.
     */
    @GetMapping("/email")
    public ResponseEntity<String> validarEmail(@RequestParam String email) {
        logger.info("Validando email: {}", email);
        boolean existe = usuarioService.existePorEmail(email);
        if (existe) {
            logger.warn("Email ya en uso: {}", email);
            return ResponseEntity.badRequest().body("⚠️ Email ya está en uso");
        }
        logger.info("Email válido: {}", email);
        return ResponseEntity.ok("✅ Email válido");
    }
}
