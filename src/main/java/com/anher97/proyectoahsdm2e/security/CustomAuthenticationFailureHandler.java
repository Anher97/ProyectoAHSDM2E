package com.anher97.proyectoahsdm2e.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Manejador personalizado de errores de autenticación en Spring Security.
 * Esta clase intercepta los intentos fallidos de inicio de sesión y devuelve un mensaje
 * de error en formato JSON apropiado según la causa del fallo.
 * Si el error se debe a que el usuario ha sido dado de baja, se informa explícitamente.
 * En caso contrario, se asume que las credenciales son incorrectas.
 */
@Component
public class CustomAuthenticationFailureHandler implements AuthenticationFailureHandler {

    /**
     * Método invocado automáticamente por Spring Security cuando ocurre un fallo de autenticación.
     * Dependiendo del mensaje de la excepción, se retorna una respuesta personalizada al cliente.
     *
     * @param request   El objeto HttpServletRequest.
     * @param response  El objeto HttpServletResponse donde se escribirá la respuesta.
     * @param exception La excepción lanzada durante el intento fallido de autenticación.
     * @throws IOException      En caso de error de entrada/salida al escribir en la respuesta.
     * @throws ServletException En caso de error con el servlet.
     */
    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                        HttpServletResponse response,
                                        AuthenticationException exception) throws IOException, ServletException {

        String message = exception.getMessage().equals("El usuario ha sido dado de baja.")
                ? "Usuario dado de baja. Contacta con un administrador."
                : "Credenciales incorrectas.";

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write("{\"error\": \"" + message + "\"}");
    }
}
