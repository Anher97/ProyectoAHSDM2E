package com.anher97.proyectoahsdm2e.config;

import com.anher97.proyectoahsdm2e.exception.CustomAccessDeniedHandler;
import com.anher97.proyectoahsdm2e.security.CustomAuthenticationFailureHandler;
import com.anher97.proyectoahsdm2e.security.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Configuración de seguridad de la aplicación.
 * <p>
 * Esta clase configura los aspectos relacionados con la autenticación, autorización, CORS (Cross-Origin Resource Sharing),
 * y la protección contra CSRF (Cross-Site Request Forgery). También configura el acceso a la interfaz de usuario de Swagger y
 * sus recursos relacionados, permitiendo que las peticiones a Swagger UI, documentación de la API y recursos estáticos no
 * sean bloqueados por las medidas de seguridad.
 * </p>
 * <p>
 * Se utiliza el servicio {@link CustomUserDetailsService} para manejar los detalles de los usuarios y sus credenciales.
 * </p>
 * <p>
 * La configuración también define el manejo de sesiones, el acceso público a ciertas rutas y el uso de formularios de login
 * y logout.
 * </p>
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomAccessDeniedHandler accessDeniedHandler;

    @Autowired
    private CustomAuthenticationFailureHandler failureHandler;

    /**
     * Constructor que inyecta el servicio personalizado de detalles de usuario.
     *
     * @param accessDeniedHandler accessDeniedHandler El manejador de acceso denegado personalizado.
     */
    public SecurityConfig(CustomAccessDeniedHandler accessDeniedHandler) {
        this.accessDeniedHandler = accessDeniedHandler;
    }

    /**
     * Configura la seguridad web de la aplicación. Incluye la gestión de CORS, CSRF, autorización de solicitudes, login,
     * logout y gestión de sesiones.
     * <p>
     * En esta configuración:
     * - Se permite el acceso público a las rutas de Swagger y recursos asociados.
     * - Se excluyen ciertas rutas del filtro CSRF para permitir un funcionamiento adecuado de Swagger UI y la documentación de la API.
     * - Se configuran las rutas públicas y privadas, requiriendo autenticación para las rutas no públicas.
     * - Se configura el formulario de login y logout, incluyendo redirección a Swagger UI tras un login exitoso.
     * - Se gestiona la sesión, restringiendo a un solo usuario por sesión.
     * </p>
     *
     * @param http Configuración de seguridad HTTP.
     * @return Un objeto {@link SecurityFilterChain} con la configuración de seguridad.
     * @throws Exception Si ocurre un error al configurar la seguridad.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers(
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/swagger-resources/**",
                                "/webjars/**",
                                "/**"
                        )
                )
                .authorizeHttpRequests(authz -> authz

                        .requestMatchers("/login").permitAll()
                        .requestMatchers("/api/public/**").permitAll()
                        .requestMatchers("/api/camiones").permitAll()
                        .requestMatchers("/api/alquileres/").permitAll()
                        .requestMatchers("/api/usuarios/**").permitAll()

                        // Rutas de Swagger
                        .requestMatchers("/swagger-ui/**").permitAll()
                        .requestMatchers("/swagger-ui.html").permitAll()
                        .requestMatchers("/v3/api-docs/**").permitAll()
                        .requestMatchers("/swagger-resources/**").permitAll()
                        .requestMatchers("/webjars/**").permitAll()

                        // Rutas que requieren roles
                        .requestMatchers("/api/usuarios/actual").hasAnyRole("ADMINISTRADOR", "EMPLEADO", "USUARIO")
                        .requestMatchers("/img/**").hasRole("ADMINISTRADOR")

                        .anyRequest().authenticated() // Requiere autenticación para cualquier otra ruta
                )
                .formLogin(form -> form
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/swagger-ui/index.html", true) // Redirige a Swagger UI después del login
                        .failureHandler(failureHandler)
                        .permitAll()
                )
                .exceptionHandling(exceptions -> exceptions
                        .accessDeniedHandler(accessDeniedHandler)
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login")
                        .clearAuthentication(true)
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                )
                .sessionManagement(session -> session
                        .invalidSessionUrl("/login")
                        .maximumSessions(1)
                        .maxSessionsPreventsLogin(true)
                );
        return http.build();
    }


    /**
     * Define el codificador de contraseñas que se utilizará para el manejo seguro de las contraseñas de los usuarios.
     * <p>
     * Se utiliza el algoritmo de encriptación {@link BCryptPasswordEncoder} con un factor de trabajo de 12.
     * </p>
     *
     * @return Un objeto {@link PasswordEncoder} para la codificación de contraseñas.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);  // Usamos BCrypt con factor de 12
    }

    /**
     * Configura el {@link AuthenticationManager}, que es responsable de autenticar a los usuarios en la aplicación.
     * Este bean se configura mediante la clase {@link AuthenticationConfiguration} proporcionada por Spring Security.
     *
     * @param authenticationConfiguration Configuración de autenticación proporcionada por Spring Security.
     * @return Un objeto {@link AuthenticationManager} para gestionar la autenticación de los usuarios.
     * @throws Exception Si ocurre un error al obtener el manager de autenticación.
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    /**
     * Configura las opciones de CORS (Cross-Origin Resource Sharing) para permitir que ciertas rutas y orígenes
     * realicen peticiones a la API, como es el caso de la interfaz de Swagger UI y el frontend.
     * <p>
     * Se permite el acceso desde orígenes específicos y se habilita el uso de cookies y credenciales.
     * </p>
     *
     * @return Un objeto {@link UrlBasedCorsConfigurationSource} con la configuración de CORS.
     */
    @Bean
    public UrlBasedCorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration corsConfig = getCorsConfiguration();

        // Configuración de CORS para todas las rutas


        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

        // ✅ REGISTRA todas las rutas necesarias:
        source.registerCorsConfiguration("/api/**", corsConfig); // <-- ESTA FALTABA PARA LAS PETICIONES
        source.registerCorsConfiguration("/login", corsConfig);
        source.registerCorsConfiguration("/logout", corsConfig); // <-- opcional pero útil
        source.registerCorsConfiguration("/swagger-ui/**", corsConfig);  // CORS para Swagger UI
        source.registerCorsConfiguration("/v3/api-docs/**", corsConfig);  // CORS para Swagger Docs
        source.registerCorsConfiguration("/swagger-resources/**", corsConfig);  // CORS para Swagger Resources
        source.registerCorsConfiguration("/webjars/**", corsConfig);  // CORS para Webjars

        return source;
    }

    private static CorsConfiguration getCorsConfiguration() {
        CorsConfiguration corsConfig = new CorsConfiguration();
        corsConfig.addAllowedOrigin("http://localhost:5173"); // Origen de tu frontend
        corsConfig.addAllowedOrigin("http://localhost:8080"); // Origen de Swagger UI (ajusta esto según tu configuración)
        corsConfig.addAllowedMethod("*"); // Permite todos los métodos (GET, POST, etc.)
        corsConfig.addAllowedHeader("*"); // Permite todos los encabezados
        corsConfig.setAllowCredentials(true); // Permite el uso de cookies y credenciales
        return corsConfig;
    }
}
