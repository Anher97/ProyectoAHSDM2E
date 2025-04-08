package com.anher97.proyectoahsdm2e.service;

import com.anher97.proyectoahsdm2e.entity.Usuario;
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
    public UsuarioService(UsuarioRepository usuarioRepository){
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Obtiene un usuario por su ID.
     * Si el usuario no se encuentra, retorna null.
     *
     * @param id El ID del usuario.
     * @return El usuario con el ID proporcionado, o null si no se encuentra.
     */
    public Usuario getUsuarioById(int id){
        return usuarioRepository.findById(id).orElse(null);
    }

    /**
     * Obtiene un usuario por su dirección de correo electrónico.
     *
     * @param email La dirección de correo electrónico del usuario.
     * @return Un objeto {@link Optional} que puede contener el usuario encontrado o estar vacío si no se encuentra.
     */
    public Optional<Usuario> getUsuarioByEmail(String email){
        return usuarioRepository.findByEmail(email);
    }

    /**
     * Guarda un nuevo usuario en el repositorio o actualiza uno existente.
     *
     * @param usuario El usuario a guardar o actualizar.
     * @return El usuario guardado o actualizado.
     */
    public Usuario saveUsuario(Usuario usuario){
        return usuarioRepository.save(usuario);
    }

    /**
     * Elimina un usuario del repositorio por su ID.
     *
     * @param id El ID del usuario a eliminar.
     */
    public void deleteUsuario(int id){
        usuarioRepository.deleteById(id);
    }

    /**
     * Obtiene una lista de todos los usuarios registrados en el repositorio.
     *
     * @return Una lista de todos los usuarios.
     */
    public List<Usuario> getAllUsuarios() {
        return usuarioRepository.findAll();
    }

    /**
     * Obtiene un usuario por su apodo.
     *
     * @param name El apodo del usuario.
     * @return Un objeto {@link Optional} que puede contener el usuario encontrado o estar vacío si no se encuentra.
     */
    public Optional<Usuario> getUsuarioByApodo(String name) {
        return usuarioRepository.findByApodo(name);
    }
}
