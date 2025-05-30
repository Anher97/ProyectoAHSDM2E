package com.anher97.proyectoahsdm2e;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal que arranca la aplicación Spring Boot del proyecto Ahsdm2E.
 *
 * <p>Esta clase contiene el método {@code main}, que es el punto de entrada
 * de la aplicación. Al ejecutarse, inicializa el contexto de Spring
 * y lanza la aplicación.</p>
 *
 * <p>La anotación {@code @SpringBootApplication} indica que esta clase es
 * la configuración principal de Spring Boot e incluye:</p>
 * <ul>
 *   <li>{@code @Configuration}: indica que es una clase de configuración.</li>
 *   <li>{@code @EnableAutoConfiguration}: habilita la configuración automática de Spring.</li>
 *   <li>{@code @ComponentScan}: permite escanear los componentes dentro del paquete base.</li>
 * </ul>
 */
@SpringBootApplication
public class ProyectoAhsdm2EApplication {

    /**
     * Método principal que se ejecuta al iniciar la aplicación.
     *
     * @param args Argumentos de línea de comandos pasados al iniciar la aplicación.
     */
    public static void main(String[] args) {
        SpringApplication.run(ProyectoAhsdm2EApplication.class, args);
    }

}
