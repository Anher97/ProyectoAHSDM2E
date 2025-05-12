package com.anher97.proyectoahsdm2e.controller;

import com.anher97.proyectoahsdm2e.dto.ErrorResponse;
import com.anher97.proyectoahsdm2e.dto.JwtResponse;
import com.anher97.proyectoahsdm2e.dto.LoginRequest;
import com.anher97.proyectoahsdm2e.entity.Usuario;
import com.anher97.proyectoahsdm2e.security.jwt.JwtUtil;
import com.anher97.proyectoahsdm2e.service.UsuarioServiceImpl;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "AuthController", description = "Controlador de autenticación")
public class AuthController {

    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;
    private final UsuarioServiceImpl usuarioService;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AuthenticationManager authManager, JwtUtil jwtUtil, UsuarioServiceImpl usuarioService, PasswordEncoder passwordEncoder) {
        this.authManager = authManager;
        this.jwtUtil = jwtUtil;
        this.usuarioService = usuarioService;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        Optional<Usuario> usuarioOpt = usuarioService.getUsuarioByApodo(request.getUsername()).stream().findFirst();

        if (usuarioOpt.isEmpty() || usuarioOpt.get().isBorrado()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse("Usuario no encontrado o borrado"));
        }

        Usuario usuario = usuarioOpt.get();

        if (!passwordEncoder.matches(request.getPassword(), usuario.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse("Credenciales inválidas"));
        }

        String token = jwtUtil.generateToken(usuario.getApodo(), usuario.getRol().name());
        return ResponseEntity.ok(new JwtResponse(token));
    }
}
