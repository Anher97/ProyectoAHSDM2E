package com.anher97.proyectoahsdm2e.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.http.ResponseEntity;

@RestController
public class LogoutController {

    // Permitir solicitudes CORS desde el frontend (ajustar URL según sea necesario)
    @CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        // Invalidar la sesión manualmente en el backend
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        // Devolver una respuesta de éxito
        return ResponseEntity.ok().build();
    }
}
