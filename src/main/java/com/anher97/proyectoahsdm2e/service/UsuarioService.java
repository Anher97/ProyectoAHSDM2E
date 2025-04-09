package com.anher97.proyectoahsdm2e.service;

import com.anher97.proyectoahsdm2e.entity.Usuario;
import com.anher97.proyectoahsdm2e.exception.RegistroBorradoException;
import com.anher97.proyectoahsdm2e.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Servicio encargado de gestionar las operaciones relacionadas con los usuarios.
 * Este servicio permite obtener, guardar, eliminar y listar usuarios.
 */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    /**
     * Constructor que inyecta el repositorio de usuarios necesario para el servicio.
     *
     * @param usuarioRepository El repositorio de usuarios.
     */
    @Autowired
    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Obtiene un usuario por su ID.
     * Si el usuario no se encuentra, retorna null.
     *
     * <p>
     * Si el usuario se encuentra y ha sido borrado, se lanza una excepción {@link RegistroBorradoException}.
     * </p>
     *
     * @param id El ID del usuario.
     * @return El usuario con el ID proporcionado, o null si no se encuentra.
     */
    public Optional<Usuario> getUsuarioById(int id) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(id);
        if (usuarioOpt.isPresent() && usuarioOpt.get().isBorrado()) {
            throw new RegistroBorradoException("El usuario con ID " + id + " ha sido borrado.");
        }
        return usuarioOpt;
    }

    /**
     * Obtiene un usuario por su dirección de correo electrónico.
     *
     * <p>
     * Si el usuario está borrado, se lanza una excepción {@link RegistroBorradoException}.
     * </p>
     *
     * @param email La dirección de correo electrónico del usuario.
     * @return Un objeto {@link Optional} que puede contener el usuario encontrado o estar vacío si no se encuentra.
     */
    public Optional<Usuario> getUsuarioByEmail(String email) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(email);
        if (usuarioOpt.isPresent() && usuarioOpt.get().isBorrado()) {
            throw new RegistroBorradoException("El usuario con email " + email + " ha sido borrado.");
        }
        return usuarioOpt;
    }

    /**
     * Guarda un nuevo usuario en el repositorio o actualiza uno existente.
     *
     * @param usuario El usuario a guardar o actualizar.
     * @return El usuario guardado o actualizado.
     */
    public Usuario saveUsuario(Usuario usuario) {
        // Verificar si ya existe un usuario activo con el mismo email
        boolean emailEnUso = usuarioRepository.findByEmailAndBorradoFalse(usuario.getEmail()).isPresent();
        if (emailEnUso) {
            throw new IllegalArgumentException("El email ya está en uso por otro usuario activo.");
        }

        // Verificar si ya existe un usuario activo con el mismo apodo
        boolean apodoEnUso = usuarioRepository.findByApodoAndBorradoFalse(usuario.getApodo()).isPresent();
        if (apodoEnUso) {
            throw new IllegalArgumentException("El apodo ya está en uso por otro usuario activo.");
        }

        return usuarioRepository.save(usuario);
    }


    /**
     * Elimina de forma lógica un usuario del repositorio por su ID.
     * <p>
     * Notifica de si el usuario se ha borrado correctamente o si ya estaba borrado.
     * </p>
     *
     * @param id El ID del usuario a eliminar.
     */
    public String deleteUsuario(int id) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(id);

        if (usuarioOpt.isEmpty()) {
            throw new IllegalArgumentException("Usuario no encontrado.");
        }

        Usuario usuario = usuarioOpt.get();

        if (usuario.isBorrado()) {
            return "El usuario ya estaba marcado como borrado.";
        }
        usuario.setBorrado(true);
        usuarioRepository.save(usuario);

        return "El usuario ha sido dado de baja correctamente.";
    }

    /**
     * Obtiene una lista de todos los usuarios registrados en el repositorio.
     *
     * @return Una lista de todos los usuarios.
     */
    public List<Usuario> getAllUsuarios() {
        return usuarioRepository.findAll()
                .stream()
                .filter(usuario -> !usuario.isBorrado())
                .toList();
    }

    /**
     * Obtiene un usuario por su apodo.
     *
     * <p>
     * Si el usuario está borrado, se lanza una excepción {@link RegistroBorradoException}.
     * </p>
     *
     * @param name El apodo del usuario.
     * @return Un objeto {@link Optional} que puede contener el usuario encontrado o estar vacío si no se encuentra.
     */
    public Optional<Usuario> getUsuarioByApodo(String name) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByApodo(name);
        if (usuarioOpt.isPresent() && usuarioOpt.get().isBorrado()) {
            throw new RegistroBorradoException("El usuario con apodo " + name + " ha sido borrado.");
        }
        return usuarioOpt;
    }

    /**
     * Restaura un usuario borrado.
     *
     * @param id El id del usuario
     * @return
     */
    public boolean restaurarUsuario(int id) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(id);

        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();

            if (!usuario.isBorrado()) {
                return false; // Ya estaba activo
            }

            // Verificar si otro usuario activo tiene el mismo email o apodo
            boolean emailDuplicado = usuarioRepository.findByEmailAndBorradoFalse(usuario.getEmail()).isPresent();
            boolean apodoDuplicado = usuarioRepository.findByApodoAndBorradoFalse(usuario.getApodo()).isPresent();

            if (emailDuplicado || apodoDuplicado) {
                throw new IllegalStateException("No se puede restaurar el usuario. El email o apodo ya está en uso por otro usuario activo.");
            }

            usuario.setBorrado(false);
            usuarioRepository.save(usuario);
            return true;
        }

        return false;
    }



    /**
     * Modifica los datos de un usuario.
     *
     * @param id El id del usuario
     * @param nuevosDatos Los nuevos datos
     * @return
     */
    public Usuario updateUsuario(int id, Usuario nuevosDatos) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(id);

        if (usuarioOpt.isPresent()) {
            Usuario existente = usuarioOpt.get();

            if (existente.isBorrado()) {
                // No se actualiza un usuario borrado
                return null;
            }

            // Validar si el nuevo email ya está en uso por otro usuario activo
            Optional<Usuario> emailUsuario = usuarioRepository.findByEmailAndBorradoFalse(nuevosDatos.getEmail());
            if (emailUsuario.isPresent() && emailUsuario.get().getIdUsuario() != id) {
                throw new IllegalArgumentException("El email ya está en uso por otro usuario.");
            }

            // Validar si el nuevo apodo ya está en uso por otro usuario activo
            Optional<Usuario> apodoUsuario = usuarioRepository.findByApodoAndBorradoFalse(nuevosDatos.getApodo());
            if (apodoUsuario.isPresent() && apodoUsuario.get().getIdUsuario() != id) {
                throw new IllegalArgumentException("El apodo ya está en uso por otro usuario.");
            }

            existente.setNombre(nuevosDatos.getNombre());
            existente.setApellido(nuevosDatos.getApellido());
            existente.setPassword(nuevosDatos.getPassword());
            existente.setEmail(nuevosDatos.getEmail());
            existente.setApodo(nuevosDatos.getApodo());
            existente.setRol(nuevosDatos.getRol());

            return usuarioRepository.save(existente);
        }

        return null;
    }

    public boolean existsByEmail(String email) {
        return usuarioRepository.findByEmailAndBorradoFalse(email).isPresent();
    }

    public boolean existsByApodo(String apodo) {
        return usuarioRepository.findByApodoAndBorradoFalse(apodo).isPresent();
    }

}
