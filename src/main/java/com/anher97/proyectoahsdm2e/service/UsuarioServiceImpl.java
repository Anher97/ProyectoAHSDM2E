package com.anher97.proyectoahsdm2e.service;

import com.anher97.proyectoahsdm2e.dto.CrearUsuarioDTO;
import com.anher97.proyectoahsdm2e.dto.UpdateUsuarioDTO;
import com.anher97.proyectoahsdm2e.entity.Usuario;
import com.anher97.proyectoahsdm2e.exception.RegistroBorradoException;
import com.anher97.proyectoahsdm2e.repository.UsuarioRepository;
import com.anher97.proyectoahsdm2e.validator.StrongPasswordValidator;
import com.anher97.proyectoahsdm2e.validator.UniqueApodoValidator;
import com.anher97.proyectoahsdm2e.validator.UniqueEmailValidator;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * Implementación del servicio {@link UsuarioService} que gestiona las operaciones relacionadas con la entidad {@link Usuario}.
 * <p>
 * Esta clase proporciona una capa de servicio completa para la gestión de usuarios, incluyendo:
 * <ul>
 *   <li>Creación y actualización de usuarios con validación completa</li>
 *   <li>Eliminación lógica y restauración de usuarios</li>
 *   <li>Validaciones personalizadas para unicidad de campos</li>
 *   <li>Codificación segura de contraseñas</li>
 *   <li>Búsqueda y filtrado de usuarios activos e inactivos</li>
 * </ul>
 *
 * @author anher97
 * @version 1.0
 * @since 1.0
 */
@Service
public class UsuarioServiceImpl implements UsuarioService {

    /**
     * Logger para registrar eventos y errores de la clase UsuarioServiceImpl.
     */
    private static final Logger logger = LoggerFactory.getLogger(UsuarioServiceImpl.class);

    /**
     * Repositorio para operaciones de persistencia de usuarios.
     */
    private final UsuarioRepository usuarioRepository;

    /**
     * Codificador de contraseñas para seguridad.
     */
    private final PasswordEncoder passwordEncoder;

    /**
     * Validador personalizado para verificar unicidad de apodos.
     */
    private final UniqueApodoValidator uniqueApodoValidator;

    /**
     * Validador personalizado para verificar unicidad de emails.
     */
    private final UniqueEmailValidator uniqueEmailValidator;

    /**
     * Validador personalizado para verificar fortaleza de contraseñas.
     */
    private final StrongPasswordValidator strongPasswordValidator;

    /**
     * Fuente de mensajes para internacionalización.
     */
    private final MessageSource messageSource;

    /**
     * Validador para anotaciones de Bean Validation.
     */
    private final Validator validator;

    /**
     * Constructor que inyecta las dependencias necesarias para el servicio de usuarios.
     * <p>
     * Inicializa todos los componentes requeridos para la gestión completa de usuarios,
     * incluyendo validadores personalizados, codificación de contraseñas y persistencia.
     *
     * @param usuarioRepository        El repositorio de usuarios para operaciones de persistencia. No puede ser null.
     * @param passwordEncoder          El codificador de contraseñas para seguridad. No puede ser null.
     * @param uniqueApodoValidator     El validador de unicidad de apodos. No puede ser null.
     * @param uniqueEmailValidator     El validador de unicidad de emails. No puede ser null.
     * @param strongPasswordValidator  El validador de fortaleza de contraseñas. No puede ser null.
     * @param messageSource           La fuente de mensajes para internacionalización. No puede ser null.
     * @param validator               El validador de Bean Validation. No puede ser null.
     *
     * @throws IllegalArgumentException si algún parámetro es null
     */
    @Autowired
    public UsuarioServiceImpl(UsuarioRepository usuarioRepository,
                              PasswordEncoder passwordEncoder,
                              UniqueApodoValidator uniqueApodoValidator,
                              UniqueEmailValidator uniqueEmailValidator,
                              StrongPasswordValidator strongPasswordValidator,
                              MessageSource messageSource,
                              Validator validator) {
        logger.info("Inicializando UsuarioServiceImpl con todas las dependencias");

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.uniqueApodoValidator = uniqueApodoValidator;
        this.uniqueEmailValidator = uniqueEmailValidator;
        this.strongPasswordValidator = strongPasswordValidator;
        this.messageSource = messageSource;
        this.validator = validator;

        logger.info("UsuarioServiceImpl inicializado correctamente");
    }

    /**
     * Convierte un DTO de creación de usuario a una entidad {@link Usuario}.
     * <p>
     * Este método actúa como un mapper entre el DTO de entrada y la entidad de dominio,
     * preservando todos los datos proporcionados sin aplicar transformaciones adicionales.
     *
     * @param dto DTO con los datos del nuevo usuario. No puede ser null.
     * @return Usuario creado a partir del DTO, nunca null.
     *
     * @throws IllegalArgumentException si el DTO es null
     * @see CrearUsuarioDTO
     * @see Usuario
     */
    @Override
    public Usuario fromDTO(CrearUsuarioDTO dto) {
        logger.debug("Convirtiendo CrearUsuarioDTO a Usuario para apodo: {}", dto != null ? dto.getApodo() : "null");

        if (dto == null) {
            logger.error("Intento de conversión con DTO null");
            throw new IllegalArgumentException("El DTO no puede ser null");
        }

        Usuario usuario = new Usuario(
                dto.getApodo(),
                dto.getNombre(),
                dto.getApellido(),
                dto.getEmail(),
                dto.getPassword(),
                dto.getTelefono(),
                dto.getRol()
        );

        logger.debug("Usuario creado exitosamente desde DTO para apodo: {}", dto.getApodo());
        return usuario;
    }

    /**
     * Busca un usuario por su ID, verificando que no esté marcado como borrado.
     * <p>
     * Este método implementa un filtro de eliminación lógica, asegurando que los usuarios
     * marcados como borrados no sean accesibles a través de esta búsqueda.
     *
     * @param id ID del usuario a buscar. Debe ser un número positivo.
     * @return {@link Optional} conteniendo el usuario si existe y no está borrado,
     *         {@link Optional#empty()} si no existe.
     *
     * @throws RegistroBorradoException si el usuario existe pero ha sido marcado como borrado.
     * @throws IllegalArgumentException si el ID es menor o igual a 0.
     *
     * @see Optional
     * @see RegistroBorradoException
     */
    @Override
    public Optional<Usuario> getUsuarioById(int id) {
        logger.debug("Buscando usuario por ID: {}", id);

        if (id <= 0) {
            logger.warn("Intento de búsqueda con ID inválido: {}", id);
            throw new IllegalArgumentException("El ID del usuario debe ser mayor que 0");
        }

        try {
            Optional<Usuario> usuarioOpt = usuarioRepository.findById(id);

            if (usuarioOpt.isPresent()) {
                Usuario usuario = usuarioOpt.get();
                logger.debug("Usuario encontrado con ID: {}, apodo: {}", id, usuario.getApodo());

                if (usuario.isBorrado()) {
                    logger.warn("Intento de acceso a usuario borrado con ID: {}", id);
                    throw new RegistroBorradoException("El usuario con ID " + id + " ha sido borrado.");
                }

                logger.debug("Usuario válido retornado para ID: {}", id);
            } else {
                logger.debug("No se encontró usuario con ID: {}", id);
            }

            return usuarioOpt;
        } catch (Exception e) {
            logger.error("Error al buscar usuario por ID {}: {}", id, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Guarda o actualiza un usuario en la base de datos aplicando las transformaciones necesarias.
     * <p>
     * Este método realiza las siguientes operaciones antes de persistir:
     * <ul>
     *   <li>Codifica la contraseña usando el encoder configurado</li>
     *   <li>Limpia espacios en blanco del número de teléfono</li>
     *   <li>Persiste el usuario en la base de datos</li>
     * </ul>
     *
     * @param usuario Usuario a guardar. No puede ser null y debe tener una contraseña válida.
     * @return Usuario guardado con los datos actualizados desde la base de datos.
     *
     * @throws IllegalArgumentException si el usuario es null o no tiene contraseña.
     * @throws RuntimeException si ocurre un error durante la persistencia.
     *
     * @see PasswordEncoder
     */
    @Override
    public Usuario saveUsuario(Usuario usuario) {
        logger.debug("Guardando usuario con apodo: {}", usuario != null ? usuario.getApodo() : "null");

        if (usuario == null) {
            logger.error("Intento de guardar usuario null");
            throw new IllegalArgumentException("El usuario no puede ser null");
        }

        if (usuario.getPassword() == null || usuario.getPassword().trim().isEmpty()) {
            logger.error("Intento de guardar usuario sin contraseña para apodo: {}", usuario.getApodo());
            throw new IllegalArgumentException("El usuario debe tener una contraseña válida");
        }

        try {
            // Codificar contraseña
            String originalPassword = usuario.getPassword();
            usuario.setPassword(passwordEncoder.encode(originalPassword));
            logger.debug("Contraseña codificada para usuario: {}", usuario.getApodo());

            // Limpiar teléfono
            if (usuario.getTelefono() != null) {
                usuario.setTelefono(usuario.getTelefono().trim());
            }

            Usuario usuarioGuardado = usuarioRepository.save(usuario);
            logger.info("Usuario guardado exitosamente con ID: {} y apodo: {}",
                    usuarioGuardado.getIdUsuario(), usuarioGuardado.getApodo());

            return usuarioGuardado;
        } catch (Exception e) {
            logger.error("Error al guardar usuario con apodo {}: {}", usuario.getApodo(), e.getMessage(), e);
            throw new RuntimeException("Error al guardar el usuario", e);
        }
    }

    /**
     * Marca un usuario como borrado implementando eliminación lógica.
     * <p>
     * Este método no elimina físicamente el registro de la base de datos, sino que
     * lo marca como borrado para mantener la integridad referencial y permitir
     * auditorías futuras.
     *
     * @param id ID del usuario a eliminar lógicamente. Debe ser mayor que 0.
     * @return Mensaje descriptivo indicando el resultado de la operación.
     *
     * @throws IllegalArgumentException si el usuario no existe o el ID es inválido.
     * @throws RuntimeException si ocurre un error durante la operación.
     */
    @Override
    public String deleteUsuario(int id) {
        logger.info("Iniciando eliminación lógica de usuario con ID: {}", id);

        if (id <= 0) {
            logger.warn("Intento de eliminación con ID inválido: {}", id);
            throw new IllegalArgumentException("El ID del usuario debe ser mayor que 0");
        }

        try {
            Optional<Usuario> usuarioOpt = usuarioRepository.findById(id);

            if (usuarioOpt.isEmpty()) {
                logger.warn("Intento de eliminar usuario inexistente con ID: {}", id);
                throw new IllegalArgumentException("Usuario no encontrado.");
            }

            Usuario usuario = usuarioOpt.get();
            logger.debug("Usuario encontrado para eliminación: {} (ID: {})", usuario.getApodo(), id);

            if (usuario.isBorrado()) {
                logger.info("Usuario con ID: {} ya estaba marcado como borrado", id);
                return "El usuario ya estaba marcado como borrado.";
            }

            usuario.setBorrado(true);
            usuarioRepository.save(usuario);

            logger.info("Usuario con ID: {} y apodo: {} marcado como borrado exitosamente", id, usuario.getApodo());
            return "El usuario ha sido dado de baja correctamente.";

        } catch (IllegalArgumentException e) {
            logger.error("Error de validación al eliminar usuario con ID {}: {}", id, e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error inesperado al eliminar usuario con ID {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Error al eliminar el usuario", e);
        }
    }

    /**
     * Busca un usuario por su apodo único.
     * <p>
     * Este método no aplica filtros de eliminación lógica, por lo que puede retornar
     * usuarios marcados como borrados. Para obtener solo usuarios activos, usar
     * {@link #getUsuarioActual(String)}.
     *
     * @param apodo Apodo del usuario a buscar. No puede ser null ni estar vacío.
     * @return {@link Optional} conteniendo el usuario si se encuentra,
     *         {@link Optional#empty()} si no existe.
     *
     * @throws IllegalArgumentException si el apodo es null o está vacío.
     *
     * @see #getUsuarioActual(String)
     */
    @Override
    public Optional<Usuario> getUsuarioByApodo(String apodo) {
        logger.debug("Buscando usuario por apodo: {}", apodo);

        if (apodo == null || apodo.trim().isEmpty()) {
            logger.warn("Intento de búsqueda con apodo inválido: {}", apodo);
            throw new IllegalArgumentException("El apodo no puede ser null ni estar vacío");
        }

        try {
            Optional<Usuario> usuarioOpt = usuarioRepository.findByApodo(apodo.trim());

            if (usuarioOpt.isPresent()) {
                logger.debug("Usuario encontrado para apodo: {}", apodo);
            } else {
                logger.debug("No se encontró usuario con apodo: {}", apodo);
            }

            return usuarioOpt;
        } catch (Exception e) {
            logger.error("Error al buscar usuario por apodo {}: {}", apodo, e.getMessage(), e);
            throw new RuntimeException("Error al buscar usuario por apodo", e);
        }
    }

    /**
     * Obtiene una lista de usuarios que tienen un email específico.
     * <p>
     * <strong>Nota:</strong> Este método filtra manualmente por email en lugar de usar
     * una consulta de base de datos optimizada. Considera refactorizar para mejorar
     * el rendimiento en bases de datos grandes.
     *
     * @param email Email a buscar. No puede ser null ni estar vacío.
     * @return Lista de usuarios con el email especificado, nunca null.
     *
     * @throws RegistroBorradoException si no se encuentra ningún usuario con el email dado.
     * @throws IllegalArgumentException si el email es null o está vacío.
     *
     * @deprecated Considera usar un método de repositorio específico para mejor rendimiento.
     */
    @Override
    public List<Usuario> getUsuarioByEmail(String email) {
        logger.debug("Buscando usuarios por email: {}", email);

        if (email == null || email.trim().isEmpty()) {
            logger.warn("Intento de búsqueda con email inválido: {}", email);
            throw new IllegalArgumentException("El email no puede ser null ni estar vacío");
        }

        try {
            List<Usuario> usuarios = usuarioRepository.findAll().stream()
                    .filter(usuario -> usuario.getEmail().equals(email.trim()))
                    .toList();

            if (usuarios.isEmpty()) {
                logger.warn("No se encontraron usuarios con email: {}", email);
                throw new RegistroBorradoException("El usuario con email " + email + " no existe o ha sido borrado.");
            }

            logger.debug("Encontrados {} usuarios con email: {}", usuarios.size(), email);
            return usuarios;

        } catch (RegistroBorradoException e) {
            logger.error("No se encontraron usuarios para email {}: {}", email, e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error al buscar usuarios por email {}: {}", email, e.getMessage(), e);
            throw new RuntimeException("Error al buscar usuarios por email", e);
        }
    }

    /**
     * Obtiene todos los usuarios del sistema, incluyendo los marcados como borrados.
     * <p>
     * <strong>Advertencia:</strong> Este método puede retornar grandes cantidades de datos.
     * Considera implementar paginación para sistemas con muchos usuarios.
     *
     * @return Lista inmutable de todos los usuarios del sistema, nunca null.
     *
     * @throws RuntimeException si ocurre un error al acceder a la base de datos.
     *
     * @see #getAllUsuariosActivos()
     */
    @Override
    public List<Usuario> getAllUsuarios() {
        logger.debug("Obteniendo todos los usuarios del sistema");

        try {
            List<Usuario> usuarios = usuarioRepository.findAll().stream().toList();
            logger.info("Obtenidos {} usuarios en total (incluyendo borrados)", usuarios.size());
            return usuarios;
        } catch (Exception e) {
            logger.error("Error al obtener todos los usuarios: {}", e.getMessage(), e);
            throw new RuntimeException("Error al obtener la lista de usuarios", e);
        }
    }

    /**
     * Obtiene todos los usuarios activos (no marcados como borrados).
     * <p>
     * Este método aplica un filtro para excluir usuarios con el flag de borrado activado,
     * proporcionando solo usuarios válidos para operaciones normales del sistema.
     *
     * @return Lista inmutable de usuarios activos, nunca null.
     *
     * @throws RuntimeException si ocurre un error al acceder a la base de datos.
     *
     * @see #getAllUsuarios()
     */
    @Override
    public List<Usuario> getAllUsuariosActivos() {
        logger.debug("Obteniendo todos los usuarios activos");

        try {
            List<Usuario> usuarios = usuarioRepository.findAll().stream()
                    .filter(usuario -> !usuario.isBorrado())
                    .toList();

            logger.info("Obtenidos {} usuarios activos", usuarios.size());
            return usuarios;
        } catch (Exception e) {
            logger.error("Error al obtener usuarios activos: {}", e.getMessage(), e);
            throw new RuntimeException("Error al obtener la lista de usuarios activos", e);
        }
    }

    /**
     * Restaura un usuario previamente marcado como borrado, verificando conflictos de unicidad.
     * <p>
     * Este método valida que no existan conflictos de apodo o email con usuarios activos
     * antes de restaurar el usuario. Si existen conflictos, la operación falla para
     * mantener la integridad de los datos.
     *
     * @param id ID del usuario a restaurar. Debe ser mayor que 0.
     * @return {@code true} si el usuario fue restaurado correctamente,
     *         {@code false} si el usuario ya estaba activo o no existe.
     *
     * @throws IllegalStateException si el apodo o email ya está en uso por otro usuario activo.
     * @throws IllegalArgumentException si el ID es inválido.
     * @throws RuntimeException si ocurre un error durante la restauración.
     */
    @Override
    public boolean restaurarUsuario(int id) {
        logger.info("Iniciando restauración de usuario con ID: {}", id);

        if (id <= 0) {
            logger.warn("Intento de restauración con ID inválido: {}", id);
            throw new IllegalArgumentException("El ID del usuario debe ser mayor que 0");
        }

        try {
            Optional<Usuario> usuarioOpt = usuarioRepository.findById(id);

            if (usuarioOpt.isPresent()) {
                Usuario usuario = usuarioOpt.get();
                logger.debug("Usuario encontrado para restauración: {} (ID: {})", usuario.getApodo(), id);

                if (!usuario.isBorrado()) {
                    logger.info("Usuario con ID: {} ya estaba activo", id);
                    return false;
                }

                // Verificar conflictos de email
                boolean emailDuplicado = usuarioRepository.findAllByEmailAndBorradoFalse(usuario.getEmail())
                        .stream().anyMatch(u -> u.getIdUsuario() != usuario.getIdUsuario());

                // Verificar conflictos de apodo
                boolean apodoDuplicado = usuarioRepository.findAllByApodoAndBorradoFalse(usuario.getApodo())
                        .stream().anyMatch(u -> u.getIdUsuario() != usuario.getIdUsuario());

                if (emailDuplicado || apodoDuplicado) {
                    logger.error("Conflicto de unicidad al restaurar usuario ID: {} - Email duplicado: {}, Apodo duplicado: {}",
                            id, emailDuplicado, apodoDuplicado);
                    throw new IllegalStateException("No se puede restaurar el usuario. El email o apodo ya está en uso por otro usuario activo.");
                }

                usuario.setBorrado(false);
                usuarioRepository.save(usuario);

                logger.info("Usuario con ID: {} y apodo: {} restaurado exitosamente", id, usuario.getApodo());
                return true;
            }

            logger.warn("No se encontró usuario con ID: {} para restaurar", id);
            return false;

        } catch (IllegalStateException e) {
            logger.error("Error de estado al restaurar usuario ID {}: {}", id, e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error inesperado al restaurar usuario ID {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Error al restaurar el usuario", e);
        }
    }

    /**
     * Actualiza los datos de un usuario existente con validación completa de unicidad.
     * <p>
     * Este método realiza las siguientes validaciones antes de actualizar:
     * <ul>
     *   <li>Verifica que el usuario exista y no esté borrado</li>
     *   <li>Valida unicidad de email y apodo entre usuarios activos</li>
     *   <li>Codifica la nueva contraseña si se proporciona</li>
     *   <li>Limpia y normaliza los datos antes de persistir</li>
     * </ul>
     *
     * @param id          ID del usuario a actualizar. Debe ser mayor que 0.
     * @param nuevosDatos DTO con los nuevos datos validados. No puede ser null.
     * @return Usuario actualizado con los nuevos datos, o null si estaba borrado o no se encontró.
     *
     * @throws IllegalArgumentException si el email o apodo ya están en uso por otro usuario,
     *                                 o si los parámetros son inválidos.
     * @throws RuntimeException si ocurre un error durante la actualización.
     *
     * @see UpdateUsuarioDTO
     * @see Valid
     */
    @Override
    public Usuario updateUsuario(int id, @Valid UpdateUsuarioDTO nuevosDatos) {
        logger.info("Iniciando actualización de usuario con ID: {}", id);

        if (id <= 0) {
            logger.warn("Intento de actualización con ID inválido: {}", id);
            throw new IllegalArgumentException("El ID del usuario debe ser mayor que 0");
        }

        if (nuevosDatos == null) {
            logger.error("Intento de actualización con DTO null para ID: {}", id);
            throw new IllegalArgumentException("Los nuevos datos no pueden ser null");
        }

        try {
            Optional<Usuario> usuarioOpt = usuarioRepository.findById(id);

            if (usuarioOpt.isPresent()) {
                Usuario existente = usuarioOpt.get();
                logger.debug("Usuario encontrado para actualización: {} (ID: {})", existente.getApodo(), id);

                if (existente.isBorrado()) {
                    logger.warn("Intento de actualizar usuario borrado con ID: {}", id);
                    return null;
                }

                // Verificar duplicados de email
                boolean emailDuplicado = usuarioRepository.findAllByEmailAndBorradoFalse(nuevosDatos.getEmail())
                        .stream().anyMatch(u -> u.getIdUsuario() != id);

                if (emailDuplicado) {
                    logger.error("Email duplicado al actualizar usuario ID {}: {}", id, nuevosDatos.getEmail());
                    throw new IllegalArgumentException("El email ya está en uso por otro usuario.");
                }

                // Verificar duplicados de apodo
                boolean apodoDuplicado = usuarioRepository.findAllByApodoAndBorradoFalse(nuevosDatos.getApodo())
                        .stream().anyMatch(u -> u.getIdUsuario() != id);

                if (apodoDuplicado) {
                    logger.error("Apodo duplicado al actualizar usuario ID {}: {}", id, nuevosDatos.getApodo());
                    throw new IllegalArgumentException("El apodo ya está en uso por otro usuario.");
                }

                // Actualizar campos
                existente.setNombre(nuevosDatos.getNombre());
                existente.setApellido(nuevosDatos.getApellido());

                // Actualizar contraseña si se proporciona
                if (nuevosDatos.getPassword() != null && !nuevosDatos.getPassword().isEmpty()) {
                    existente.setPassword(passwordEncoder.encode(nuevosDatos.getPassword()));
                    logger.debug("Contraseña actualizada para usuario ID: {}", id);
                }

                existente.setEmail(nuevosDatos.getEmail());
                existente.setApodo(nuevosDatos.getApodo());
                existente.setTelefono(nuevosDatos.getTelefono().trim());
                existente.setRol(nuevosDatos.getRol());

                Usuario usuarioActualizado = usuarioRepository.save(existente);
                logger.info("Usuario actualizado exitosamente con ID: {} y apodo: {}", id, usuarioActualizado.getApodo());

                return usuarioActualizado;
            }

            logger.warn("No se encontró usuario con ID: {} para actualizar", id);
            return null;

        } catch (IllegalArgumentException e) {
            logger.error("Error de validación al actualizar usuario ID {}: {}", id, e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error inesperado al actualizar usuario ID {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Error al actualizar el usuario", e);
        }
    }

    /**
     * Obtiene el usuario actualmente autenticado basado en su apodo.
     * <p>
     * Este método es específicamente para obtener usuarios activos durante el proceso
     * de autenticación, filtrando automáticamente usuarios borrados.
     *
     * @param apodo Apodo del usuario autenticado. No puede ser null ni estar vacío.
     * @return Usuario correspondiente al apodo, nunca null.
     *
     * @throws RegistroBorradoException si el usuario está borrado o no existe.
     * @throws IllegalArgumentException si el apodo es inválido.
     *
     * @see #getUsuarioByApodo(String)
     */
    @Override
    public Usuario getUsuarioActual(String apodo) {
        logger.debug("Obteniendo usuario actual para apodo: {}", apodo);

        if (apodo == null || apodo.trim().isEmpty()) {
            logger.warn("Intento de obtener usuario actual con apodo inválido: {}", apodo);
            throw new IllegalArgumentException("El apodo no puede ser null ni estar vacío");
        }

        try {
            Usuario usuario = usuarioRepository.findByApodo(apodo.trim())
                    .filter(u -> !u.isBorrado())
                    .orElseThrow(() -> {
                        logger.error("Usuario autenticado no encontrado o borrado para apodo: {}", apodo);
                        return new RegistroBorradoException("El usuario autenticado ha sido borrado o no existe.");
                    });

            logger.debug("Usuario actual obtenido exitosamente: {} (ID: {})", usuario.getApodo(), usuario.getIdUsuario());
            return usuario;

        } catch (RegistroBorradoException e) {
            logger.error("Error al obtener usuario actual para apodo {}: {}", apodo, e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error inesperado al obtener usuario actual para apodo {}: {}", apodo, e.getMessage(), e);
            throw new RuntimeException("Error al obtener el usuario actual", e);
        }
    }

    /**
     * Verifica si existe un usuario con el apodo especificado.
     * <p>
     * Este método consulta la existencia sin cargar la entidad completa,
     * optimizando el rendimiento para verificaciones de unicidad.
     *
     * @param apodo Apodo a verificar. No puede ser null ni estar vacío.
     * @return {@code true} si existe un usuario con ese apodo, {@code false} en caso contrario.
     *
     * @throws IllegalArgumentException si el apodo es null o está vacío.
     * @throws RuntimeException si ocurre un error al consultar la base de datos.
     */
    @Override
    public boolean existePorApodo(String apodo) {
        logger.debug("Verificando existencia de usuario por apodo: {}", apodo);

        if (apodo == null || apodo.trim().isEmpty()) {
            logger.warn("Intento de verificación con apodo inválido: {}", apodo);
            throw new IllegalArgumentException("El apodo no puede ser null ni estar vacío");
        }

        try {
            boolean existe = usuarioRepository.existsByApodo(apodo.trim());
            logger.debug("Resultado de verificación de apodo {}: {}", apodo, existe);
            return existe;
        } catch (Exception e) {
            logger.error("Error al verificar existencia por apodo {}: {}", apodo, e.getMessage(), e);
            throw new RuntimeException("Error al verificar la existencia del apodo", e);
        }
    }

    /**
     * Verifica si existe un usuario con el email especificado.
     * <p>
     * Este método consulta la existencia sin cargar la entidad completa,
     * optimizando el rendimiento para verificaciones de unicidad.
     *
     * @param email Email a verificar. No puede ser null ni estar vacío.
     * @return {@code true} si existe un usuario con ese email, {@code false} en caso contrario.
     *
     * @throws IllegalArgumentException si el email es null o está vacío.
     * @throws RuntimeException si ocurre un error al consultar la base de datos.
     */
    @Override
    public boolean existePorEmail(String email) {
        logger.debug("Verificando existencia de usuario por email: {}", email);

        if (email == null || email.trim().isEmpty()) {
            logger.warn("Intento de verificación con email inválido: {}", email);
            throw new IllegalArgumentException("El email no puede ser null ni estar vacío");
        }

        try {
            boolean existe = usuarioRepository.existsByEmail(email.trim());
            logger.debug("Resultado de verificación de email {}: {}", email, existe);
            return existe;
        } catch (Exception e) {
            logger.error("Error al verificar existencia por email {}: {}", email, e.getMessage(), e);
            throw new RuntimeException("Error al verificar la existencia del email", e);
        }
    }

    /**
     * Valida un campo individual del DTO de creación de usuario, aplicando validaciones estándar y personalizadas.
     * <p>
     * Este método combina las validaciones de Bean Validation con validadores personalizados específicos
     * para campos críticos como apodo, email y contraseña. Los errores se acumulan en el BindingResult
     * para procesamiento posterior.
     * <p>
     * <strong>Campos con validación personalizada:</strong>
     * <ul>
     *   <li><strong>apodo:</strong> Unicidad en el sistema</li>
     *   <li><strong>email:</strong> Unicidad en el sistema</li>
     *   <li><strong>password:</strong> Fortaleza según políticas de seguridad</li>
     * </ul>
     * <p>
     * <strong>Otros campos</strong> (nombre, apellido, teléfono) son validados únicamente
     * por anotaciones estándar de Bean Validation.
     *
     * @param crearUsuarioDTO DTO con los datos a validar. No puede ser null.
     * @param nombreCampo     Nombre del campo específico a validar. No puede ser null ni estar vacío.
     * @param result          Objeto que acumula los errores de validación. No puede ser null.
     *
     * @throws IllegalArgumentException si algún parámetro es null o inválido.
     * @throws RuntimeException si ocurre un error durante la validación.
     *
     * @see CrearUsuarioDTO
     * @see BindingResult
     * @see UniqueApodoValidator
     * @see UniqueEmailValidator
     * @see StrongPasswordValidator
     */
    @Override
    public void validarCampo(CrearUsuarioDTO crearUsuarioDTO, String nombreCampo, BindingResult result) {
        logger.debug("Iniciando validación del campo: {} para DTO de usuario", nombreCampo);

        if (crearUsuarioDTO == null) {
            logger.error("Intento de validación con DTO null");
            throw new IllegalArgumentException("El DTO no puede ser null");
        }

        if (nombreCampo == null || nombreCampo.trim().isEmpty()) {
            logger.error("Intento de validación con nombre de campo inválido: {}", nombreCampo);
            throw new IllegalArgumentException("El nombre del campo no puede ser null ni estar vacío");
        }

        if (result == null) {
            logger.error("Intento de validación con BindingResult null");
            throw new IllegalArgumentException("El BindingResult no puede ser null");
        }

        try {
            // Aplicar validaciones estándar de Bean Validation
            Set<ConstraintViolation<CrearUsuarioDTO>> violations = validator.validateProperty(crearUsuarioDTO, nombreCampo);
            for (ConstraintViolation<CrearUsuarioDTO> violation : violations) {
                result.addError(new FieldError("usuarioDTO", nombreCampo, violation.getMessage()));
                logger.debug("Violación de Bean Validation para campo {}: {}", nombreCampo, violation.getMessage());
            }

            // Aplicar validaciones personalizadas según el campo
            switch (nombreCampo) {
                case "apodo" -> {
                    if (crearUsuarioDTO.getApodo() != null &&
                            !uniqueApodoValidator.isValid(crearUsuarioDTO.getApodo(), null)) {
                        String mensaje = messageSource.getMessage("usuario.apodo.unique", null, Locale.getDefault());
                        result.addError(new FieldError("usuarioDTO", "apodo", mensaje));
                        logger.debug("Validación de unicidad fallida para apodo: {}", crearUsuarioDTO.getApodo());
                    }
                }
                case "email" -> {
                    if (crearUsuarioDTO.getEmail() != null &&
                            !uniqueEmailValidator.isValid(crearUsuarioDTO.getEmail(), null)) {
                        String mensaje = messageSource.getMessage("usuario.email.unique", null, Locale.getDefault());
                        result.addError(new FieldError("usuarioDTO", "email", mensaje));
                        logger.debug("Validación de unicidad fallida para email: {}", crearUsuarioDTO.getEmail());
                    }
                }
                case "password" -> {
                    if (crearUsuarioDTO.getPassword() != null &&
                            !strongPasswordValidator.isValid(crearUsuarioDTO.getPassword(), null)) {
                        String mensaje = messageSource.getMessage("usuario.password.weak", null, Locale.getDefault());
                        result.addError(new FieldError("usuarioDTO", "password", mensaje));
                        logger.debug("Validación de fortaleza de contraseña fallida");
                    }
                }
                default -> {
                    logger.debug("Campo {} validado solo con anotaciones estándar", nombreCampo);
                }
            }

            int erroresEncontrados = result.getFieldErrorCount(nombreCampo);
            if (erroresEncontrados > 0) {
                logger.info("Campo {} falló validación con {} errores", nombreCampo, erroresEncontrados);
            } else {
                logger.debug("Campo {} validado exitosamente", nombreCampo);
            }

        } catch (Exception e) {
            logger.error("Error inesperado durante validación del campo {}: {}", nombreCampo, e.getMessage(), e);
            throw new RuntimeException("Error durante la validación del campo " + nombreCampo, e);
        }
    }
}