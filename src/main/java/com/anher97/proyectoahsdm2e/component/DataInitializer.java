package com.anher97.proyectoahsdm2e.component;

import com.anher97.proyectoahsdm2e.entity.Alquiler;
import com.anher97.proyectoahsdm2e.entity.Camion;
import com.anher97.proyectoahsdm2e.entity.Usuario;
import com.anher97.proyectoahsdm2e.entity.Valoracion;
import com.anher97.proyectoahsdm2e.repository.AlquilerRepository;
import com.anher97.proyectoahsdm2e.repository.CamionRepository;
import com.anher97.proyectoahsdm2e.repository.UsuarioRepository;
import com.anher97.proyectoahsdm2e.repository.ValoracionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
 * <p>
 * El uso de logs permite registrar eventos importantes durante la inicialización,
 * facilitando el seguimiento y diagnóstico.
 * </p>
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final UsuarioRepository usuarioRepository;
    private final CamionRepository camionRepository;
    private final AlquilerRepository alquilerRepository;
    private final ValoracionRepository valoracionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder; // Inyectamos el PasswordEncoder para codificar contraseñas

    /**
     * Constructor que inyecta los repositorios necesarios para la inicialización de datos.
     *
     * @param usuarioRepository    Repositorio para acceder a la entidad {@link Usuario}.
     * @param camionRepository     Repositorio para acceder a la entidad {@link Camion}.
     * @param alquilerRepository   Repositorio para acceder a la entidad {@link Alquiler}.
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
     * Se registran logs informativos para indicar el progreso de la inicialización.
     *
     * @param args Argumentos de línea de comandos (no utilizados en este caso).
     * @throws Exception Si ocurre un error durante la inicialización.
     */
    @Override
    public void run(String... args) throws Exception {
        if (usuarioRepository.count() == 0) {
            logger.info("Inicializando usuarios de prueba...");
            usuarioRepository.save(new Usuario("Cliente1", "Juan", "Pérez", "juan.perez@correo.com", passwordEncoder.encode("12345"), "654123789", Usuario.Rol.CLIENTE));
            usuarioRepository.save(new Usuario("Cliente2", "Ana", "García", "ana.garcia@correo.com", passwordEncoder.encode("12345"), "987654321", Usuario.Rol.CLIENTE));
            usuarioRepository.save(new Usuario("Admin", "Pedro", " Rodríguez", "pedro.rodriguez@correo.com",  passwordEncoder.encode("12345"),"123456789", Usuario.Rol.ADMINISTRADOR));
            usuarioRepository.save(new Usuario("Empleado", "Luis", " Rodríguez", "luis.rodriguez@correo.com",  passwordEncoder.encode("12345"), "543210987", Usuario.Rol.EMPLEADO));
            logger.info("Usuarios inicializados correctamente.");
        } else {
            logger.info("Usuarios ya existen en la base de datos. Se omite la inicialización.");
        }

        if (camionRepository.count() == 0) {
            logger.info("Inicializando camiones de prueba...");
            camionRepository.save(new Camion("Mercedes", "Actros", 2020, 120.0, true, "Camión de carga pesada, ideal para transporte largo.", "Mercedes_Actros.jpg"));
            camionRepository.save(new Camion("Volvo", "FH16", 2021, 150.0, true, "Camión con capacidad para 40 toneladas.", "Volvo_FH16.jpg"));
            camionRepository.save(new Camion("Scania", "R450", 2022, 180.0, true, "Camión con capacidad para 50 toneladas.", "Scania_R450.jpg"));
            camionRepository.save(new Camion("Mercedes", "Arocs", 2023, 140.0, true, "Camión diseñado para obras y transporte de materiales pesados.", "Mercedes_Arocs.jpg"));
            camionRepository.save(new Camion("Volvo", "FMX", 2024, 160.0, true, "Camión de construcción con gran capacidad para terrenos difíciles.", "Volvo_FMX.jpg"));
            camionRepository.save(new Camion("Scania", "S730", 2023, 200.0, true, "Camión premium de alta gama para largas distancias.", "Scania_S730.jpg"));
            logger.info("Camiones inicializados correctamente.");
        } else {
            logger.info("Camiones ya existen en la base de datos. Se omite la inicialización.");
        }

        if (alquilerRepository.count() == 0) {
            logger.info("Inicializando alquileres de prueba...");
            alquilerRepository.save(new Alquiler(
                    usuarioRepository.findById(1).orElse(null),
                    camionRepository.findById(1).orElse(null),
                    LocalDate.parse("2025-04-10"),
                    LocalDate.parse("2025-04-15"),
                    600.0,
                    Alquiler.Estado.FINALIZADO
            ));
            alquilerRepository.save(new Alquiler(
                    usuarioRepository.findById(2).orElse(null),
                    camionRepository.findById(2).orElse(null),
                    LocalDate.parse("2025-04-12"),
                    LocalDate.parse("2025-04-18"),
                    900.0,
                    Alquiler.Estado.FINALIZADO
            ));
            logger.info("Alquileres inicializados correctamente.");
        } else {
            logger.info("Alquileres ya existen en la base de datos. Se omite la inicialización.");
        }

        if (valoracionRepository.count() == 0) {
            logger.info("Inicializando valoraciones de prueba...");
            Usuario cliente1 = usuarioRepository.findById(1).orElse(null);
            Usuario cliente2 = usuarioRepository.findById(2).orElse(null);

            if (cliente1 != null && cliente2 != null) {
                for (int i = 1; i <= 6; i++) {
                    Camion camion = camionRepository.findById(i).orElse(null);
                    if (camion != null) {
                        switch (i) {
                            case 1 -> {
                                valoracionRepository.save(new Valoracion(camion, cliente1, "Fantástico rendimiento en largas distancias. Muy recomendable.", 5));
                                valoracionRepository.save(new Valoracion(camion, cliente2, "Demasiado consumo de combustible para mi gusto.", 2));
                            }
                            case 2 -> {
                                valoracionRepository.save(new Valoracion(camion, cliente1, "Cómodo y fácil de manejar incluso en ciudad.", 4));
                                valoracionRepository.save(new Valoracion(camion, cliente2, "El sistema de frenos falló en una pendiente. Peligroso.", 1));
                                valoracionRepository.save(new Valoracion(camion, cliente1, "En general bien, aunque algo ruidoso.", 3));
                            }
                            case 3 -> {
                                valoracionRepository.save(new Valoracion(camion, cliente1, "Espacioso y potente. Ideal para cargas pesadas.", 5));
                                valoracionRepository.save(new Valoracion(camion, cliente2, "No funcionó bien el aire acondicionado. Incómodo en verano.", 2));
                            }
                            case 4 -> {
                                valoracionRepository.save(new Valoracion(camion, cliente1, "Perfecto para obras, gran estabilidad y fuerza.", 5));
                                valoracionRepository.save(new Valoracion(camion, cliente2, "No se adapta bien al terreno irregular, esperaba más.", 3));
                                valoracionRepository.save(new Valoracion(camion, cliente1, "Buen comportamiento general. Repetiría.", 4));
                            }
                            case 5 -> {
                                valoracionRepository.save(new Valoracion(camion, cliente1, "Gran capacidad de carga, y sorprendentemente ágil.", 4));
                                valoracionRepository.save(new Valoracion(camion, cliente2, "Problemas eléctricos durante el viaje. No me gustó.", 2));
                            }
                            case 6 -> {
                                valoracionRepository.save(new Valoracion(camion, cliente1, "Lujo total en la conducción. Una experiencia premium.", 5));
                                valoracionRepository.save(new Valoracion(camion, cliente2, "Demasiado caro para lo que ofrece. No lo alquilaría otra vez.", 2));
                                valoracionRepository.save(new Valoracion(camion, cliente1, "Perfecto para trayectos largos, aunque algo pesado.", 4));
                            }
                        }
                    }
                }
                logger.info("Valoraciones inicializadas correctamente.");
            } else {
                logger.warn("No se pudieron inicializar valoraciones porque no se encontraron los usuarios necesarios.");
            }
        } else {
            logger.info("Valoraciones ya existen en la base de datos. Se omite la inicialización.");
        }
    }
}
