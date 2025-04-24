package com.anher97.proyectoahsdm2e.component;

import com.anher97.proyectoahsdm2e.entity.Alquiler;
import com.anher97.proyectoahsdm2e.entity.Camion;
import com.anher97.proyectoahsdm2e.entity.Usuario;
import com.anher97.proyectoahsdm2e.entity.Valoracion;
import com.anher97.proyectoahsdm2e.repository.AlquilerRepository;
import com.anher97.proyectoahsdm2e.repository.CamionRepository;
import com.anher97.proyectoahsdm2e.repository.UsuarioRepository;
import com.anher97.proyectoahsdm2e.repository.ValoracionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Componente encargado de inicializar los datos de la base de datos al arrancar la aplicación.
 * Implementa la interfaz {@link CommandLineRunner} para ejecutar código de inicialización
 * cuando la aplicación arranca. Este componente crea usuarios, camiones, alquileres y valoraciones
 * en la base de datos si no existen previamente.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final CamionRepository camionRepository;
    private final AlquilerRepository alquilerRepository;
    private final ValoracionRepository valoracionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder; // Inyectamos el PasswordEncoder para codificar contraseñas

    /**
     * Constructor que inyecta los repositorios necesarios para la inicialización de datos.
     *
     * @param usuarioRepository Repositorio para acceder a la entidad {@link Usuario}.
     * @param camionRepository Repositorio para acceder a la entidad {@link Camion}.
     * @param alquilerRepository Repositorio para acceder a la entidad {@link Alquiler}.
     * @param valoracionRepository Repositorio para acceder a la entidad {@link Valoracion}.
     */
    public DataInitializer(UsuarioRepository usuarioRepository, CamionRepository camionRepository, AlquilerRepository alquilerRepository, ValoracionRepository valoracionRepository) {
        this.usuarioRepository = usuarioRepository;
        this.camionRepository = camionRepository;
        this.alquilerRepository = alquilerRepository;
        this.valoracionRepository = valoracionRepository;
    }

    /**
     * Método que se ejecuta al iniciar la aplicación. Este método inicializa los datos
     * de la base de datos si no existen previamente, evitando la duplicación de registros.
     * Se crean usuarios, camiones, alquileres y valoraciones con datos de prueba.
     *
     * @param args Argumentos de línea de comandos (no utilizados en este caso).
     * @throws Exception Si ocurre un error durante la inicialización.
     */
    @Override
    public void run(String... args) throws Exception {
        // Verificar si ya existen usuarios, para evitar duplicados
        if (usuarioRepository.count() == 0) {
            // Crear usuarios de prueba y guardarlos
            usuarioRepository.save(new Usuario("Cliente1", "Juan","Pérez", "juan.perez@correo.com", passwordEncoder.encode("12345"), Usuario.Rol.CLIENTE));
            usuarioRepository.save(new Usuario("Cliente2", "Ana", "García", "ana.garcia@correo.com", passwordEncoder.encode("12345"), Usuario.Rol.CLIENTE));
            usuarioRepository.save(new Usuario("Admin","Pedro"," Rodríguez", "pedro.rodriguez@correo.com", passwordEncoder.encode("12345"), Usuario.Rol.ADMINISTRADOR));
            usuarioRepository.save(new Usuario("Empleado","Luis"," Rodríguez", "luis.rodriguez@correo.com", passwordEncoder.encode("12345"), Usuario.Rol.EMPLEADO));
        }

        // Verificar si ya existen camiones, para evitar duplicados
        if (camionRepository.count() == 0) {
            // Insertar camiones de prueba
            camionRepository.save(new Camion("Mercedes", "Actros", 2020, 120.0, true, "Camión de carga pesada, ideal para transporte largo.", "Mercedes_Actros.jpg"));
            camionRepository.save(new Camion("Volvo", "FH16", 2021, 150.0, true, "Camión con capacidad para 40 toneladas.", "Volvo_FH16.jpg"));
            camionRepository.save(new Camion("Scania", "R450", 2022, 180.0, false, "Camión con capacidad para 50 toneladas.", "Scania_R450.jpg"));
        }

        // Verificar si ya existen alquileres, para evitar duplicados
        if (alquilerRepository.count() == 0) {
            // Insertar alquileres de prueba
            alquilerRepository.save(new Alquiler(
                    usuarioRepository.findById(1).orElse(null), // Obtener el usuario por id
                    camionRepository.findById(1).orElse(null), // Obtener el camión por id
                    LocalDate.parse("2025-04-10"),  // Convertir String a LocalDate
                    LocalDate.parse("2025-04-15"),  // Convertir String a LocalDate
                    600.0,
                    Alquiler.Estado.PENDIENTE  // Usar el enum Estado
            ));

            alquilerRepository.save(new Alquiler(
                    usuarioRepository.findById(2).orElse(null), // Obtener el usuario por id
                    camionRepository.findById(2).orElse(null), // Obtener el camión por id
                    LocalDate.parse("2025-04-12"),  // Convertir String a LocalDate
                    LocalDate.parse("2025-04-18"),  // Convertir String a LocalDate
                    900.0,
                    Alquiler.Estado.PENDIENTE  // Usar el enum Estado
            ));
        }

        // Verificar si ya existen valoraciones, para evitar duplicados
        if (valoracionRepository.count() == 0) {
            // Insertar valoraciones de prueba
            valoracionRepository.save(new Valoracion(
                    camionRepository.findById(1).orElse(null), // Obtener el camión por id
                    usuarioRepository.findById(1).orElse(null), // Obtener el usuario por id
                    "Muy buen camión, cómodo y eficiente.",
                    4
            ));
            valoracionRepository.save(new Valoracion(
                    camionRepository.findById(2).orElse(null), // Obtener el camión por id
                    usuarioRepository.findById(2).orElse(null), // Obtener el usuario por id
                    "Excelente camión, excelente servicio.",
                    5
            ));
        }
    }
}
