package com.anher97.proyectoahsdm2e.component;

import com.anher97.proyectoahsdm2e.filter.ClearSessionCookieFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Clase de configuración de filtros en la aplicación.
 * Esta clase configura los filtros de servlet, específicamente el filtro {@link ClearSessionCookieFilter},
 * que se registra para las rutas específicas.
 */
@Configuration
public class FilterConfig {

    /**
     * Registra un filtro para limpiar las cookies de sesión en ciertas rutas.
     * Este filtro se aplica a las rutas de la interfaz de usuario de Swagger ("/swagger-ui/**").
     *
     * @return El objeto {@link FilterRegistrationBean} configurado con el filtro {@link ClearSessionCookieFilter}.
     */
    @Bean
    public FilterRegistrationBean<ClearSessionCookieFilter> clearSessionCookieFilter() {
        // Crear el objeto de registro para el filtro
        FilterRegistrationBean<ClearSessionCookieFilter> registrationBean = new FilterRegistrationBean<>();

        // Establecer el filtro a usar
        registrationBean.setFilter(new ClearSessionCookieFilter());

        // Definir las rutas a las que se aplicará el filtro (por ejemplo, todas las rutas de Swagger)
        registrationBean.addUrlPatterns("/swagger-ui/**");  // O las rutas que te interesen

        // Retornar el registro configurado
        return registrationBean;
    }
}
