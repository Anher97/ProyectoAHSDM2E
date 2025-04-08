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

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final CamionRepository camionRepository;
    private final AlquilerRepository alquilerRepository;
    private final ValoracionRepository valoracionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder; // Inyectamos el PasswordEncoder

    // Inyectamos los repositorios en el constructor
    public DataInitializer(UsuarioRepository usuarioRepository, CamionRepository camionRepository, AlquilerRepository alquilerRepository, ValoracionRepository valoracionRepository) {
        this.usuarioRepository = usuarioRepository;
        this.camionRepository = camionRepository;
        this.alquilerRepository = alquilerRepository;
        this.valoracionRepository = valoracionRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Verificamos si ya existen usuarios, para evitar duplicados
        if (usuarioRepository.count() == 0) {
            // Crear usuarios y guardarlos
            usuarioRepository.save(new Usuario("JPerez", "Juan","Pérez", "juan.perez@correo.com", passwordEncoder.encode("12345"), Usuario.Rol.CLIENTE));
            usuarioRepository.save(new Usuario("AGarcia", "Ana", "García", "ana.garcia@correo.com", passwordEncoder.encode("12345"), Usuario.Rol.CLIENTE));
            usuarioRepository.save(new Usuario("PRodriguez","Pedro"," Rodríguez", "pedro.rodriguez@correo.com", passwordEncoder.encode("12345"), Usuario.Rol.ADMINISTRADOR));
            usuarioRepository.save(new Usuario("LRodriguez","Luis"," Rodríguez", "luis.rodriguez@correo.com", passwordEncoder.encode("12345"), Usuario.Rol.EMPLEADO));
        }

        // Verificamos si ya existen camiones, para evitar duplicados
        if (camionRepository.count() == 0) {
            // Insertar camiones
            camionRepository.save(new Camion("Mercedes", "Actros", 2020, 120.0, true, "Camión de carga pesada, ideal para transporte largo."));
            camionRepository.save(new Camion("Volvo", "FH16", 2021, 150.0, true, "Camión con capacidad para 40 toneladas."));
            camionRepository.save(new Camion("Scania", "R450", 2022, 180.0, false, "Camión con capacidad para 50 toneladas."));
        }

        // Verificamos si ya existen alquileres, para evitar duplicados
        if (alquilerRepository.count() == 0) {
            // Insertar alquileres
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
        // Verificamos si ya existen valoraciones, para evitar duplicados
        if (valoracionRepository.count() == 0) {
            valoracionRepository.save( new Valoracion(
                    camionRepository.findById(1).orElse(null),
                    // Obtener el camión por id
                    usuarioRepository.findById(1).orElse(null),
                    // Obtener el usuario por id
                    "Muy buen camión, cómodo y eficiente.",
                    4
            ));
            valoracionRepository.save( new Valoracion(
                    camionRepository.findById(2).orElse(null),
                    // Obtener el camión por id
                    usuarioRepository.findById(2).orElse(null),
                    // Obtener el usuario por id
                    "Excelente camión, excelente servicio.",
                    5
            ));
        }
    }
}
