package com.anher97.proyectoahsdm2e.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

/**
 * Configuración de CORS para la aplicación web.
 * Esta clase proporciona la configuración necesaria para permitir solicitudes CORS
 * (Cross-Origin Resource Sharing) desde dominios específicos hacia las rutas de la API.
 *
 * Se configura tanto en el nivel de anotación {@link WebMvcConfigurer} como mediante un filtro adicional
 * para asegurar que las solicitudes de origen cruzado sean correctamente gestionadas.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * Configura los mapeos CORS para las rutas de la API.
     * Se permite el acceso desde el frontend en desarrollo (localhost:5173) y se configuran los métodos
     * HTTP y encabezados permitidos para las solicitudes CORS.
     *
     * @param registry El registro de CORS que permite definir las configuraciones específicas para las rutas.
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // Permite solicitudes CORS para todas las rutas que comienzan con /api
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:5173")  // Permite solicitudes desde el frontend de Vue
                .allowedMethods("GET", "POST", "PUT", "DELETE")  // Los métodos que el servidor manejará
                .allowedHeaders("*")  // Permite todos los encabezados
                .allowCredentials(true)  // Permite el envío de credenciales
                .maxAge(3600);  // Establece el tiempo de cacheo de la respuesta CORS
    }

    /**
     * Configura un filtro adicional para gestionar las solicitudes CORS preflight.
     * Este filtro permite el manejo adecuado de solicitudes OPTIONS que los navegadores envían
     * antes de realizar la solicitud principal en un contexto de CORS.
     *
     * @return El filtro {@link CorsFilter} configurado para gestionar las solicitudes CORS.
     */
    @Bean
    public CorsFilter corsFilter() {
        // Crear la fuente de configuración para las reglas CORS
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

        // Crear la configuración CORS
        CorsConfiguration config = new CorsConfiguration();

        // Permitir el envío de credenciales (como cookies o cabeceras de autenticación)
        config.setAllowCredentials(true);

        // Permitir solicitudes desde el frontend de Vue
        config.addAllowedOrigin("http://localhost:5173");

        // Permitir todos los encabezados
        config.addAllowedHeader("*");

        // Permitir todos los métodos (GET, POST, etc.)
        config.addAllowedMethod("*");

        // Registrar la configuración para todas las rutas que comienzan con /api
        source.registerCorsConfiguration("/api/**", config);

        // Retornar el filtro configurado
        return new CorsFilter(source);
    }
}
