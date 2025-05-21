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
     * @param args Argumentos de línea de comandos (no utilizados en este caso).
     * @throws Exception Si ocurre un error durante la inicialización.
     */
    @Override
    public void run(String... args) throws Exception {
        // Verificar si ya existen usuarios, para evitar duplicados
        if (usuarioRepository.count() == 0) {
            // Crear usuarios de prueba y guardarlos
            usuarioRepository.save(new Usuario("Cliente1", "Juan", "Pérez", "juan.perez@correo.com", passwordEncoder.encode("12345"), "654123789", Usuario.Rol.CLIENTE));
            usuarioRepository.save(new Usuario("Cliente2", "Ana", "García", "ana.garcia@correo.com", passwordEncoder.encode("12345"), "987654321", Usuario.Rol.CLIENTE));
            usuarioRepository.save(new Usuario("Admin", "Pedro", " Rodríguez", "pedro.rodriguez@correo.com",  passwordEncoder.encode("12345"),"123456789", Usuario.Rol.ADMINISTRADOR));
            usuarioRepository.save(new Usuario("Empleado", "Luis", " Rodríguez", "luis.rodriguez@correo.com",  passwordEncoder.encode("12345"), "543210987", Usuario.Rol.EMPLEADO));
        }

        // Verificar si ya existen camiones, para evitar duplicados
        if (camionRepository.count() == 0) {
            // Insertar camiones de prueba
            camionRepository.save(new Camion("Mercedes", "Actros", 2020, 120.0, true, "Camión de carga pesada, ideal para transporte largo.", "Mercedes_Actros.jpg"));
            camionRepository.save(new Camion("Volvo", "FH16", 2021, 150.0, true, "Camión con capacidad para 40 toneladas.", "Volvo_FH16.jpg"));
            camionRepository.save(new Camion("Scania", "R450", 2022, 180.0, false, "Camión con capacidad para 50 toneladas.", "Scania_R450.jpg"));
            // Nuevos camiones añadidos:
            camionRepository.save(new Camion("Mercedes", "Arocs", 2023, 140.0, true, "Camión diseñado para obras y transporte de materiales pesados.", "Mercedes_Arocs.jpg"));
            camionRepository.save(new Camion("Volvo", "FMX", 2024, 160.0, true, "Camión de construcción con gran capacidad para terrenos difíciles.", "Volvo_FMX.jpg"));
            camionRepository.save(new Camion("Scania", "S730", 2023, 200.0, false, "Camión premium de alta gama para largas distancias.", "Scania_S730.jpg"));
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
        if (valoracionRepository.count() == 0) {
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
            }
        }
    }
}
