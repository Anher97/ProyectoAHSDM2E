package com.anher97.proyectoahsdm2e.service;

import com.anher97.proyectoahsdm2e.dto.CrearUsuarioDTO;
import com.anher97.proyectoahsdm2e.dto.UpdateUsuarioDTO;
import com.anher97.proyectoahsdm2e.entity.Usuario;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz que define los métodos del servicio relacionado con la gestión de usuarios.
 * Proporciona funcionalidades como creación, modificación, recuperación, eliminación lógica y validación de usuarios.
 */
public interface UsuarioService {

    /**
     * Convierte un DTO de creación de usuario a una entidad {@link Usuario}.
     *
     * @param dto Objeto DTO con los datos para crear un usuario.
     * @return Objeto de tipo Usuario.
     */
    Usuario fromDTO(CrearUsuarioDTO dto);

    /**
     * Busca un usuario por su ID.
     *
     * @param id ID del usuario a buscar.
     * @return Un {@link Optional} con el usuario si se encuentra.
     */
    Optional<Usuario> getUsuarioById(int id);

    /**
     * Guarda un nuevo usuario o actualiza uno existente.
     *
     * @param usuario Usuario a guardar o actualizar.
     * @return El usuario guardado.
     */
    Usuario saveUsuario(Usuario usuario);

    /**
     * Elimina de forma lógica un usuario (marcándolo como inactivo).
     *
     * @param id ID del usuario a eliminar.
     * @return Mensaje con el resultado de la operación.
     */
    String deleteUsuario(int id);

    /**
     * Busca un usuario por su apodo (nombre de usuario).
     *
     * @param name Apodo a buscar.
     * @return Un {@link Optional} con el usuario si se encuentra.
     */
    Optional<Usuario> getUsuarioByApodo(String name);

    /**
     * Obtiene todos los usuarios con un email específico.
     *
     * @param email Email a buscar.
     * @return Lista de usuarios con ese email.
     */
    List<Usuario> getUsuarioByEmail(String email);

    /**
     * Retorna la lista de todos los usuarios del sistema.
     *
     * @return Lista de usuarios.
     */
    List<Usuario> getAllUsuarios();

    /**
     * Retorna una lista de usuarios que están activos (no eliminados lógicamente).
     *
     * @return Lista de usuarios activos.
     */
    List<Usuario> getAllUsuariosActivos();

    /**
     * Restaura un usuario previamente eliminado lógicamente.
     *
     * @param id ID del usuario a restaurar.
     * @return true si se restauró correctamente, false si no se encontró o ya estaba activo.
     */
    boolean restaurarUsuario(int id);

    /**
     * Actualiza los datos de un usuario específico.
     *
     * @param id          ID del usuario a actualizar.
     * @param nuevosDatos Objeto DTO con los nuevos datos del usuario.
     * @return Usuario actualizado.
     */
    Usuario updateUsuario(int id, @Valid UpdateUsuarioDTO nuevosDatos);

    /**
     * Obtiene el usuario actual autenticado por su apodo.
     *
     * @param apodo Apodo del usuario autenticado.
     * @return El usuario actual.
     */
    Usuario getUsuarioActual(String apodo);

    /**
     * Verifica si existe un usuario con el apodo dado.
     *
     * @param apodo Apodo a verificar.
     * @return true si existe, false en caso contrario.
     */
    boolean existePorApodo(String apodo);

    /**
     * Verifica si existe un usuario con el email dado.
     *
     * @param email Email a verificar.
     * @return true si existe, false en caso contrario.
     */
    boolean existePorEmail(String email);

    /**
     * Valida un campo específico de un DTO de creación de usuario.
     *
     * @param crearUsuarioDTO DTO que contiene los datos del usuario.
     * @param nombreCampo     Nombre del campo a validar.
     * @param result          Objeto que recoge los errores de validación.
     */
    void validarCampo(CrearUsuarioDTO crearUsuarioDTO, String nombreCampo, BindingResult result);
}
