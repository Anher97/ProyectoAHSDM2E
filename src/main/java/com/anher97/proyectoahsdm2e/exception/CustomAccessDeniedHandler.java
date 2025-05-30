package com.anher97.proyectoahsdm2e.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Manejador personalizado para denegación de acceso en Spring Security.
 * Se encarga de interceptar intentos de acceso no autorizados y devolver un
 * mensaje JSON con el código HTTP 403 (Forbidden).
 */
@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    /**
     * Maneja la excepción de acceso denegado configurando la respuesta HTTP con
     * estado 403 y un mensaje JSON informativo.
     *
     * @param request  La petición HTTP que generó el acceso denegado.
     * @param response La respuesta HTTP que será enviada al cliente.
     * @param accessDeniedException La excepción lanzada por la denegación de acceso.
     * @throws IOException Si ocurre un error al escribir en la respuesta.
     */
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType("application/json");
        String jsonResponse = "{\"message\":\"No tienes permisos para acceder a este recurso.\"}";
        response.getWriter().write(jsonResponse);
    }
}
