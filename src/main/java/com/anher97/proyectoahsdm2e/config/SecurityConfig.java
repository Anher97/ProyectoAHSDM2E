package com.anher97.proyectoahsdm2e.config;

import com.anher97.proyectoahsdm2e.security.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // Configurar CORS
        http.cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeHttpRequests(authz -> authz
                        // Rutas públicas
                        .requestMatchers("/api/users/register").permitAll()  // Registro público
                        .requestMatchers("/api/public/**").permitAll()  // Rutas públicas
                        .requestMatchers("/api/usuarios").permitAll()  // Ruta de usuarios pública
                        .requestMatchers("/api/camiones").permitAll()
                        // Rutas protegidas por roles
                        .requestMatchers("/api/admin/**").hasAuthority("ADMIN")
                        .requestMatchers("/api/user/**").hasAnyAuthority("USER", "ADMIN")
                        .anyRequest().authenticated()  // Cualquier otra petición requiere autenticación
                )
                .formLogin(form -> form
                        .loginProcessingUrl("/api/login")  // URL del formulario de login
                        .defaultSuccessUrl("/swagger-ui/index.html", true)  // Redirección en éxito
                        .permitAll()  // Permite acceso a todos
                )
                .logout(withDefaults())  // Logout por defecto
                .sessionManagement(session -> session
                        .invalidSessionUrl("/api/login")  // URL en caso de sesión inválida
                        .maximumSessions(1)  // Limita las sesiones a 1 por usuario
                        .maxSessionsPreventsLogin(false)  // Evita iniciar una nueva sesión si ya existe una
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);  // Usamos BCrypt con factor de 12
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    // Configuración de CORS
    @Bean
    public UrlBasedCorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration corsConfig = new CorsConfiguration();
        corsConfig.addAllowedOrigin("http://localhost:5173"); // Permite solicitudes desde tu frontend
        corsConfig.addAllowedMethod("*"); // Permite todos los métodos (GET, POST, etc.)
        corsConfig.addAllowedHeader("*"); // Permite todos los encabezados
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfig);  // Configurar CORS para todas las rutas
        return source;
    }
}
