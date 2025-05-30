package com.anher97.proyectoahsdm2e.controller;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador para manejar la funcionalidad de cierre de sesión (logout).
 * <p>
 * Este controlador invalida la sesión del usuario, limpia el contexto de seguridad
 * y borra la cookie de sesión en la respuesta.
 * </p>
 */
@RestController
@Tag(name = "LogoutController", description = "Controlador para cierre de sesión")
public class LogoutController {

    private static final Logger logger = LoggerFactory.getLogger(LogoutController.class);

    /**
     * Endpoint para cerrar la sesión del usuario.
     * <p>
     * Este método invalida la sesión HTTP, limpia el contexto de seguridad y elimina
     * la cookie de sesión configurando su max-age a 0.
     * </p>
     *
     * @param request  Objeto HttpServletRequest para invalidar la sesión.
     * @param response Objeto HttpServletResponse para modificar las cookies.
     * @return ResponseEntity con código 200 OK si el logout fue exitoso.
     */
    @CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
    @PostMapping("/logout")
    @Operation(
            summary = "Cerrar sesión",
            description = "Invalida la sesión del usuario, limpia el contexto de seguridad y elimina la cookie de sesión.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Logout exitoso"),
            }
    )
    public ResponseEntity<?> logout(HttpServletRequest request, HttpServletResponse response) {
        logger.info("Solicitud de logout recibida");

        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
            logger.info("Sesión invalidada");
        } else {
            logger.warn("No existía sesión activa para invalidar");
        }

        SecurityContextHolder.clearContext();
        logger.info("Contexto de seguridad limpiado");

        // Limpiar cookie JSESSIONID
        response.setHeader("Set-Cookie", "JSESSIONID=; HttpOnly; Secure; SameSite=Strict; Max-Age=0");
        logger.info("Cookie JSESSIONID eliminada en la respuesta");

        return ResponseEntity.ok().build();
    }
}
