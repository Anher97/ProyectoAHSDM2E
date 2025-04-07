package com.anher97.proyectoahsdm2e.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class WebConfig implements WebMvcConfigurer {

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

    // Esta configuración adicional para el manejo de preflight requests
    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        config.addAllowedOrigin("http://localhost:5173");  // Permite el frontend de Vue
        config.addAllowedHeader("*");  // Permite todos los encabezados
        config.addAllowedMethod("*");  // Permite todos los métodos (GET, POST, etc.)
        source.registerCorsConfiguration("/api/**", config);
        return new CorsFilter(source);
    }
}
