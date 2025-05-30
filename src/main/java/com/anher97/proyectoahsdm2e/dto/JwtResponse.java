package com.anher97.proyectoahsdm2e.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO que representa la respuesta que contiene el token JWT generado.
 * <p>
 * Se utiliza para enviar el token de autenticación al cliente luego de un login exitoso.
 * </p>
 */
@Getter
@Setter
public class JwtResponse {

    /**
     * Token JWT generado para la autenticación.
     * -- GETTER --
     *  Obtiene el token JWT.
     *
     * @return el token JWT.

     */
    private String token;

    /**
     * Constructor que inicializa el token JWT.
     *
     * @param token Token JWT generado.
     */
    public JwtResponse(String token) {
        this.token = token;
    }

}
