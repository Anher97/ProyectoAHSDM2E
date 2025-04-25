package com.anher97.proyectoahsdm2e.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class LoginController {

    @CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
    @PostMapping("/login")
    public String login(HttpSession session) {
        // Obtén el usuario autenticado a través de Spring Security
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName(); // Nombre de usuario
        String role = authentication.getAuthorities().toString(); // Rol del usuario

        // Guarda el nombre de usuario y rol en la sesión
        session.setAttribute("username", username);
        session.setAttribute("role", role);

        return "Inicio de sesión exitoso";
    }

}
