package com.anher97.proyectoahsdm2e.security.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

/**
 * Utilidad para generación, validación y extracción de información de tokens JWT.
 */
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expirationMs}")
    private long expirationMs;

    /**
     * Genera un token JWT con el nombre de usuario y el rol proporcionados.
     *
     * @param username nombre de usuario
     * @param role rol del usuario
     * @return token JWT firmado
     */
    public String generateToken(String username, String role) {
        return Jwts.builder()
                .setSubject(username)
                .claim("apodo", username)
                .claim("rol", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(getKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Extrae el nombre de usuario desde el token.
     *
     * @param token el token JWT
     * @return el nombre de usuario
     */
    public String extractUsername(String token) {
        return parseClaims(token).getSubject();
    }

    /**
     * Extrae el rol del usuario desde el token.
     *
     * @param token el token JWT
     * @return el rol del usuario
     */
    public String extractRole(String token) {
        return parseClaims(token).get("role", String.class);
    }

    /**
     * Verifica si el token es válido (firma válida y no expirado).
     *
     * @param token el token JWT
     * @return true si es válido, false en caso contrario
     */
    public boolean isTokenValid(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Obtiene las claims del token JWT.
     *
     * @param token el token
     * @return las claims contenidas en el token
     */
    private Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Devuelve la clave secreta como objeto Key.
     *
     * @return la clave para firmar/verificar tokens
     */
    private Key getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }
}
