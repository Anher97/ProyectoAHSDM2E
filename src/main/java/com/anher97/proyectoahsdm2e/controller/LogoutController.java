package com.anher97.proyectoahsdm2e.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.http.ResponseEntity;

@RestController
public class LogoutController {

    // Permitir solicitudes CORS desde el frontend (ajustar URL según sea necesario)
    @CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request, HttpServletResponse response) {
        // Invalidar la sesión manualmente en el backend
        request.getSession().invalidate();

        // Limpiar el contexto de seguridad
        SecurityContextHolder.clearContext();

        // Limpiar las cookies del navegador
        response.setHeader("Set-Cookie", "JSESSIONID=; HttpOnly; Secure; SameSite=Strict; Max-Age=0");


        // Devolver una respuesta de éxito
        return ResponseEntity.ok().build();
    }
}
