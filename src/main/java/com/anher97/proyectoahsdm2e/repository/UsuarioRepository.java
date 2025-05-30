package com.anher97.proyectoahsdm2e.repository;

import com.anher97.proyectoahsdm2e.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para la entidad {@link Usuario}.
 * Proporciona métodos CRUD y consultas específicas relacionadas con los usuarios.
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    /**
     * Busca un usuario por su correo electrónico.
     *
     * @param email El correo electrónico del usuario.
     * @return Un {@link Optional} que puede contener el usuario si existe.
     */
    Optional<Usuario> findByEmail(String email);

    /**
     * Busca un usuario por su apodo.
     *
     * @param apodo El apodo del usuario.
     * @return Un {@link Optional} que puede contener el usuario si existe.
     */
    Optional<Usuario> findByApodo(String apodo);

    /**
     * Obtiene una lista de usuarios que tienen el correo electrónico dado y que no están marcados como borrados.
     *
     * @param email El correo electrónico para filtrar.
     * @return Lista de usuarios activos con ese correo electrónico.
     */
    List<Usuario> findAllByEmailAndBorradoFalse(String email);

    /**
     * Obtiene una lista de usuarios que tienen el apodo dado y que no están marcados como borrados.
     *
     * @param apodo El apodo para filtrar.
     * @return Lista de usuarios activos con ese apodo.
     */
    List<Usuario> findAllByApodoAndBorradoFalse(String apodo);

    /**
     * Verifica si existe un usuario con un apodo determinado.
     *
     * @param apodo El apodo a verificar.
     * @return true si existe, false en caso contrario.
     */
    boolean existsByApodo(String apodo);

    /**
     * Verifica si existe un usuario con un correo electrónico determinado.
     *
     * @param email El correo electrónico a verificar.
     * @return true si existe, false en caso contrario.
     */
    boolean existsByEmail(String email);
}
