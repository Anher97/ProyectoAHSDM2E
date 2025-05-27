package com.anher97.proyectoahsdm2e.service;

import com.anher97.proyectoahsdm2e.entity.Camion;
import com.anher97.proyectoahsdm2e.entity.Usuario;
import com.anher97.proyectoahsdm2e.entity.Valoracion;
import com.anher97.proyectoahsdm2e.repository.CamionRepository;
import com.anher97.proyectoahsdm2e.repository.UsuarioRepository;
import com.anher97.proyectoahsdm2e.repository.ValoracionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Servicio encargado de gestionar las operaciones relacionadas con las valoraciones.
 * Este servicio permite crear nuevas valoraciones y obtener las valoraciones de un camión.
 */
@Service
public class ValoracionServiceImpl implements ValoracionService {

    private final ValoracionRepository valoracionRepository;
    private final CamionRepository camionRepository;
    private final UsuarioRepository usuarioRepository;

    /**
     * Constructor que inyecta los repositorios necesarios para el servicio de valoraciones.
     *
     * @param valoracionRepository El repositorio de valoraciones.
     * @param camionRepository     El repositorio de camiones.
     * @param usuarioRepository    El repositorio de usuarios.
     */
    @Autowired
    public ValoracionServiceImpl(ValoracionRepository valoracionRepository, CamionRepository camionRepository, UsuarioRepository usuarioRepository) {
        this.valoracionRepository = valoracionRepository;
        this.camionRepository = camionRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Crea una nueva valoración para un camión realizado por un usuario.
     *
     * La puntuación de la valoración debe estar entre 1 y 5, de lo contrario se lanzará una excepción.
     * Si no se encuentra el camión o el usuario, también se lanzará una excepción.
     *
     * @param camionId  El ID del camión que se está valorando.
     * @param usuarioId El ID del usuario que realiza la valoración.
     * @param comentario El comentario que acompaña la valoración.
     * @param puntuacion La puntuación de la valoración, debe estar entre 1 y 5.
     * @return La nueva valoración creada.
     * @throws IllegalArgumentException Si la puntuación es inválida o si el camión o usuario no se encuentran.
     */
    public Valoracion crearValoracion(int camionId, int usuarioId, String comentario, int puntuacion) {
        // Validación de la puntuación
        if (puntuacion < 1 || puntuacion > 5) {
            throw new IllegalArgumentException("La puntuación debe ser entre 1 y 5.");
        }

        // Buscar el camión y el usuario en sus respectivos repositorios
        Optional<Camion> camionOpt = camionRepository.findById(camionId);
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(usuarioId);

        // Comprobar si el camión o el usuario no existen
        if (camionOpt.isEmpty() || usuarioOpt.isEmpty()) {
            throw new IllegalArgumentException("Camión o Usuario no encontrados.");
        }

        // Obtener las instancias de camión y usuario
        Camion camion = camionOpt.get();
        Usuario usuario = usuarioOpt.get();

        // Crear la nueva valoración
        Valoracion valoracion = new Valoracion();
        valoracion.setCamion(camion);
        valoracion.setUsuario(usuario);
        valoracion.setComentario(comentario);
        valoracion.setPuntuacion(puntuacion);

        // Guardar y devolver la valoración creada
        return valoracionRepository.save(valoracion);
    }

    /**
     * Obtiene todas las valoraciones asociadas a un camión específico.
     *
     * @param camionId El ID del camión cuyos comentarios se desean obtener.
     * @return Una lista de valoraciones para el camión con el ID proporcionado.
     */
    public List<Valoracion> obtenerValoracionesDeCamion(int camionId) {
        // Buscar todas las valoraciones asociadas al camión
        return valoracionRepository.findByCamion_IdCamion(camionId);
    }

    /**
     * Obtiene todas las valoraciones realizadas por un usuario específico.
     *
     * @param usuarioId El ID del usuario cuyos comentarios se desean obtener.
     * @return Una lista de valoraciones para el camión con el ID proporcionado.
     */
    public List<Valoracion> obtenerValoracionesDeUsuario(int usuarioId) {
        // Buscar todas las valoraciones realizadas por el usuario
        return valoracionRepository.findByUsuario_IdUsuario(usuarioId);
    }

    public Valoracion crearValoracionPorNombre(String marca, String modelo, String apodo, String comentario, int puntuacion) {
        if (puntuacion < 1 || puntuacion > 5) {
            throw new IllegalArgumentException("La puntuación debe ser entre 1 y 5.");
        }

        Optional<Camion> camionOpt = camionRepository.findByMarcaAndModelo(marca, modelo);
        Optional<Usuario> usuarioOpt = usuarioRepository.findByApodo(apodo);

        if (camionOpt.isEmpty() || usuarioOpt.isEmpty()) {
            throw new IllegalArgumentException("Camión o Usuario no encontrados.");
        }

        Valoracion valoracion = new Valoracion();
        valoracion.setCamion(camionOpt.get());
        valoracion.setUsuario(usuarioOpt.get());
        valoracion.setComentario(comentario);
        valoracion.setPuntuacion(puntuacion);

        return valoracionRepository.save(valoracion);
    }

}
