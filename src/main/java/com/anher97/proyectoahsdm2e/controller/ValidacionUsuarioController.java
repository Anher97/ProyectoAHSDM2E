package com.anher97.proyectoahsdm2e.controller;

import com.anher97.proyectoahsdm2e.service.UsuarioServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "ValidacionUsuario", description = "Validación de apodo y email de usuarios")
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
    @Operation(
            summary = "Validar apodo",
            description = "Verifica si un apodo ya está registrado en el sistema.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Apodo válido y disponible"),
                    @ApiResponse(responseCode = "400", description = "Apodo ya está en uso")
            }
    )
    public ResponseEntity<String> validarApodo(
            @Parameter(description = "Apodo a validar", required = true)
            @RequestParam String apodo) {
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
    @Operation(
            summary = "Validar email",
            description = "Verifica si un email ya está registrado en el sistema.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Email válido y disponible"),
                    @ApiResponse(responseCode = "400", description = "Email ya está en uso")
            }
    )
    public ResponseEntity<String> validarEmail(
            @Parameter(description = "Email a validar", required = true)
            @RequestParam String email) {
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
