package com.anher97.proyectoahsdm2e.controller;

import com.anher97.proyectoahsdm2e.dto.ErrorResponse;
import com.anher97.proyectoahsdm2e.dto.JwtResponse;
import com.anher97.proyectoahsdm2e.dto.LoginRequest;
import com.anher97.proyectoahsdm2e.entity.Usuario;
import com.anher97.proyectoahsdm2e.security.jwt.JwtUtil;
import com.anher97.proyectoahsdm2e.service.UsuarioServiceImpl;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

/**
 * Controlador REST para la autenticación de usuarios.
 * <p>
 * Proporciona un endpoint para iniciar sesión y obtener un token JWT.
 * </p>
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "AuthController", description = "Controlador de autenticación")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;
    private final UsuarioServiceImpl usuarioService;
    private final PasswordEncoder passwordEncoder;

    /**
     * Constructor para inyección de dependencias.
     *
     * @param authManager     Componente para manejar la autenticación.
     * @param jwtUtil         Utilidad para generación y validación de tokens JWT.
     * @param usuarioService  Servicio para acceder a datos de usuarios.
     * @param passwordEncoder Codificador para validar contraseñas.
     */
    public AuthController(AuthenticationManager authManager, JwtUtil jwtUtil, UsuarioServiceImpl usuarioService, PasswordEncoder passwordEncoder) {
        this.authManager = authManager;
        this.jwtUtil = jwtUtil;
        this.usuarioService = usuarioService;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Endpoint para iniciar sesión.
     * <p>
     * Recibe las credenciales (apodo y contraseña) y devuelve un token JWT si la autenticación es exitosa.
     * </p>
     *
     * @param request Objeto que contiene el apodo y la contraseña del usuario.
     * @return ResponseEntity con el token JWT o un mensaje de error.
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        logger.info("Intento de login para usuario '{}'", request.getUsername());

        Optional<Usuario> usuarioOpt = usuarioService.getUsuarioByApodo(request.getUsername());

        if (usuarioOpt.isEmpty() || usuarioOpt.get().isBorrado()) {
            logger.warn("Usuario '{}' no encontrado o está marcado como borrado", request.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse("Usuario no encontrado o borrado"));
        }

        Usuario usuario = usuarioOpt.get();

        if (!passwordEncoder.matches(request.getPassword(), usuario.getPassword())) {
            logger.warn("Intento de login fallido para usuario '{}': credenciales inválidas", request.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse("Credenciales inválidas"));
        }

        String token = jwtUtil.generateToken(usuario.getApodo(), usuario.getRol().name());
        logger.info("Login exitoso para usuario '{}'", request.getUsername());
        return ResponseEntity.ok(new JwtResponse(token));
    }
}
