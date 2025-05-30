package com.anher97.proyectoahsdm2e.controller;

import com.anher97.proyectoahsdm2e.dto.CrearUsuarioDTO;
import com.anher97.proyectoahsdm2e.dto.UpdateUsuarioDTO;
import com.anher97.proyectoahsdm2e.entity.Usuario;
import com.anher97.proyectoahsdm2e.repository.UsuarioRepository;
import com.anher97.proyectoahsdm2e.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Controlador encargado de manejar las peticiones relacionadas con los usuarios.
 * Proporciona métodos para obtener, crear, eliminar y listar usuarios.
 * <p>
 * Todos los métodos en este controlador incluyen el registro del usuario que realiza la solicitud
 * y sus roles, lo que permite realizar auditoría en el sistema.
 * </p>
 *
 * @author anher97
 * @version 1.0
 * @since 1.0
 */
@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios", description = "API para gestionar los usuarios del sistema")
public class UsuarioController {

    private static final Logger logger = LoggerFactory.getLogger(UsuarioController.class);

    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;

    /**
     * Constructor del controlador de usuarios.
     *
     * @param usuarioService Servicio para operaciones de usuarios
     * @param usuarioRepository Repositorio para acceso a datos de usuarios
     */
    public UsuarioController(UsuarioService usuarioService, UsuarioRepository usuarioRepository) {
        this.usuarioService = usuarioService;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Crea un nuevo usuario.
     * <p>
     * Este método maneja las solicitudes POST para crear un nuevo usuario en el sistema.
     * Si la creación es exitosa, se retorna el usuario con un código de estado HTTP 201 (Created).
     * </p>
     *
     * @param crearUsuarioDTO El objeto {@link CrearUsuarioDTO} que contiene los datos del usuario a crear.
     * @param result Resultado de la validación automática de Bean Validation
     * @return {@link ResponseEntity} con el mensaje de confirmación y el código de estado HTTP 201,
     *         o un mapa de errores con código HTTP 400 si hay errores de validación.
     */
    @PostMapping("/crear")
    @Operation(
            summary = "Crear un nuevo usuario",
            description = "Este método permite crear un nuevo usuario en el sistema.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Usuario creado"),
                    @ApiResponse(responseCode = "400", description = "Solicitud incorrecta")
            }
    )
    public ResponseEntity<?> createUsuario(@Valid @RequestBody CrearUsuarioDTO crearUsuarioDTO, BindingResult result) {
        logger.info("Iniciando proceso de creación de usuario");

        if (result.hasErrors()) {
            Map<String, String> errores = obtenerErrores(result);
            logger.warn("Errores de validación al crear usuario: {}", errores);
            return ResponseEntity.badRequest().body(errores);
        }

        // Validación manual para teléfono:
        BindingResult telefonoResult = new org.springframework.validation.BeanPropertyBindingResult(crearUsuarioDTO, "crearUsuarioDTO");
        usuarioService.validarCampo(crearUsuarioDTO, "telefono", telefonoResult);
        if (telefonoResult.hasErrors()) {
            Map<String, String> erroresTelefono = obtenerErrores(telefonoResult);
            logger.warn("Errores de validación de teléfono: {}", erroresTelefono);
            return ResponseEntity.badRequest().body(erroresTelefono);
        }

        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String loggedInUser = authentication.getName();

            Usuario usuario = usuarioService.fromDTO(crearUsuarioDTO);
            Usuario newUsuario = usuarioService.saveUsuario(usuario);

            logger.info("Usuario creado exitosamente. Usuario logueado: {}, Teléfono persistido: '{}'",
                    loggedInUser, newUsuario.getTelefono());

            return ResponseEntity.status(HttpStatus.CREATED).body("Usuario creado correctamente");

        } catch (Exception e) {
            logger.error("Error interno al crear usuario: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error interno del servidor: " + e.getMessage()));
        }
    }

    /**
     * Obtiene un usuario por su ID.
     * <p>
     * Este método maneja las solicitudes GET para obtener un usuario mediante su identificador.
     * Si el usuario existe, se retorna con un código de estado HTTP 200 (OK), de lo contrario,
     * se retorna HTTP 404 (Not Found).
     * </p>
     *
     * @param id El identificador del usuario que se desea obtener.
     * @return {@link ResponseEntity} con el usuario solicitado o HTTP 404 si no se encuentra.
     */
    @GetMapping("/{id}")
    @Operation(
            summary = "Obtener usuario por ID",
            description = "Este método permite obtener un usuario del sistema utilizando su ID.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
                    @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
            }
    )
    public ResponseEntity<Optional<Usuario>> getUsuarioById(@PathVariable("id") @Parameter(description = "ID del usuario") int id) {
        logger.debug("Buscando usuario con ID: {}", id);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInUser = authentication.getName();
        String loggedInUserAuthority = authentication.getAuthorities().iterator().next().getAuthority();

        Optional<Usuario> usuario = usuarioService.getUsuarioById(id);
        if (usuario.isPresent()) {
            logger.info("Usuario encontrado con ID: {}. Usuario logueado: {}, Rol: {}",
                    id, loggedInUser, loggedInUserAuthority);
            return new ResponseEntity<>(usuario, HttpStatus.OK);
        } else {
            logger.warn("Usuario no encontrado con ID: {}", id);
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Obtiene un usuario por su email.
     * <p>
     * Este método maneja las solicitudes GET para obtener un usuario mediante su dirección de email.
     * Si el usuario con el email proporcionado existe, se retorna con un código de estado HTTP 200 (OK),
     * de lo contrario, se retorna HTTP 404 (Not Found).
     * </p>
     *
     * @param email El email del usuario que se desea obtener.
     * @return {@link ResponseEntity} con la lista de usuarios que coinciden con el email
     *         o HTTP 404 si no se encuentra ninguno.
     */
    @GetMapping("/email/{email}")
    @Operation(
            summary = "Obtener usuario por email",
            description = "Este método permite obtener un usuario del sistema utilizando su dirección de email.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
                    @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
            }
    )
    public ResponseEntity<List<Usuario>> getUsuarioByEmail(@PathVariable("email") @Parameter(description = "Email del usuario") String email) {
        logger.debug("Buscando usuario con email: {}", email);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInUser = authentication.getName();

        List<Usuario> usuarios = usuarioService.getUsuarioByEmail(email);
        if (!usuarios.isEmpty()) {
            logger.info("Usuarios encontrados con email: {}. Usuario logueado: {}", email, loggedInUser);
            return new ResponseEntity<>(usuarios, HttpStatus.OK);
        } else {
            logger.warn("No se encontraron usuarios con email: {}", email);
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Obtiene un usuario por su apodo.
     * <p>
     * Este método maneja las solicitudes GET para obtener un usuario mediante su apodo.
     * Si el usuario con el apodo proporcionado existe, se retorna con un código de estado HTTP 200 (OK),
     * de lo contrario, se retorna HTTP 404 (Not Found).
     * </p>
     *
     * @param apodo El apodo del usuario que se desea obtener.
     * @return {@link ResponseEntity} con el usuario solicitado o HTTP 404 si no se encuentra.
     */
    @GetMapping("/usuario/{apodo}")
    @Operation(
            summary = "Obtener usuario por apodo",
            description = "Este método permite obtener un usuario del sistema utilizando su apodo.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
                    @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
            }
    )
    public ResponseEntity<Optional<Usuario>> getUsuarioByApodo(@PathVariable("apodo") @Parameter(description = "Apodo del usuario") String apodo) {
        logger.debug("Buscando usuario con apodo: {}", apodo);

        Optional<Usuario> usuarios = usuarioService.getUsuarioByApodo(apodo);
        if (!usuarios.isEmpty()) {
            logger.info("Usuario encontrado con apodo: {}", apodo);
            return new ResponseEntity<>(usuarios, HttpStatus.OK);
        } else {
            logger.warn("No se encontró usuario con apodo: {}", apodo);
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Obtiene todos los usuarios.
     * <p>
     * Este método maneja las solicitudes GET para obtener una lista de todos los usuarios en el sistema.
     * Si la lista de usuarios está vacía, se retorna HTTP 204 (No Content), de lo contrario, se retorna HTTP 200 (OK).
     * </p>
     *
     * @return {@link ResponseEntity} con la lista de usuarios o HTTP 204 si no hay usuarios.
     */
    @GetMapping("/all")
    @Operation(
            summary = "Obtener todos los usuarios",
            description = "Este método permite obtener todos los usuarios del sistema.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Usuarios encontrados"),
                    @ApiResponse(responseCode = "204", description = "No hay usuarios")
            }
    )
    public ResponseEntity<List<Usuario>> getAllUsuarios() {
        logger.debug("Obteniendo todos los usuarios del sistema");


        List<Usuario> usuarios = usuarioService.getAllUsuarios();
        if (usuarios.isEmpty()) {
            logger.info("No se encontraron usuarios en el sistema");
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }

        logger.info("Se encontraron {} usuarios.", usuarios.size());
        return new ResponseEntity<>(usuarios, HttpStatus.OK);
    }

    /**
     * Obtiene todos los usuarios activos.
     * <p>
     * Este método maneja las solicitudes GET para obtener una lista de todos los usuarios no borrados en el sistema.
     * Si la lista de usuarios está vacía, se retorna HTTP 204 (No Content), de lo contrario, se retorna HTTP 200 (OK).
     * </p>
     *
     * @return {@link ResponseEntity} con la lista de usuarios activos o HTTP 204 si no hay usuarios.
     */
    @GetMapping
    @Operation(
            summary = "Obtener todos los usuarios activos",
            description = "Este método permite obtener todos los usuarios activos (no borrados) del sistema.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Usuarios encontrados"),
                    @ApiResponse(responseCode = "204", description = "No hay usuarios")
            }
    )
    public ResponseEntity<List<Usuario>> getAllUsuariosActivos() {
        logger.debug("Obteniendo todos los usuarios activos del sistema");

        List<Usuario> usuarios = usuarioService.getAllUsuariosActivos();
        if (usuarios.isEmpty()) {
            logger.info("No se encontraron usuarios activos en el sistema");
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }

        logger.info("Se encontraron {} usuarios activos. ", usuarios.size());
        return new ResponseEntity<>(usuarios, HttpStatus.OK);
    }

    /**
     * Obtiene el usuario actual que está autenticado.
     * <p>
     * Este método maneja las solicitudes GET para obtener los datos del usuario actualmente autenticado en el sistema.
     * Retorna información básica del usuario como apodo y rol.
     * </p>
     *
     * @return {@link ResponseEntity} con un mapa que contiene el apodo y rol del usuario actual,
     *         o HTTP 404 si el usuario no se encuentra.
     */
    @GetMapping("/actual")
    @Operation(
            summary = "Obtener el usuario autenticado",
            description = "Este método permite obtener el usuario actualmente autenticado en el sistema.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
                    @ApiResponse(responseCode = "403", description = "Acceso denegado")
            }
    )
    public ResponseEntity<Map<String, String>> getUsuarioActual() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        logger.debug("Obteniendo datos del usuario actual: {}", username);

        Usuario usuario = usuarioService.getUsuarioActual(username);

        Map<String, String> userDetails = new HashMap<>();
        userDetails.put("apodo", usuario.getApodo());
        userDetails.put("rol", usuario.getRol().toString());

        logger.info("Datos del usuario actual obtenidos: apodo={}, rol={}", usuario.getApodo(), usuario.getRol());
        return ResponseEntity.ok(userDetails);
    }

    /**
     * Elimina un usuario por su ID.
     * <p>
     * Este método maneja las solicitudes DELETE para eliminar un usuario mediante su identificador.
     * El usuario se marca como borrado (soft delete) en lugar de eliminarse físicamente.
     * </p>
     *
     * @param id El identificador del usuario que se desea eliminar.
     * @return {@link ResponseEntity} con un mensaje de confirmación y código de estado HTTP 200
     *         si la eliminación es exitosa.
     */
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar usuario por ID",
            description = "Este método permite eliminar un usuario del sistema utilizando su ID.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Usuario eliminado o ya estaba eliminado"),
                    @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
            }
    )
    public ResponseEntity<Map<String, String>> deleteUsuario(@PathVariable("id") @Parameter(description = "ID del usuario") int id) {
        logger.info("Iniciando eliminación del usuario con ID: {}", id);

        String mensaje = usuarioService.deleteUsuario(id);

        logger.info("Usuario eliminado. ID: {}, Mensaje: {}", id,  mensaje);
        return ResponseEntity.ok(Map.of("message", mensaje));
    }

    /**
     * Restaura un usuario borrado por su ID.
     * <p>
     * Este método maneja las solicitudes PUT para restaurar un usuario previamente marcado como borrado.
     * Si la restauración es exitosa, se retorna un código de estado HTTP 200 (OK).
     * </p>
     *
     * @param id El identificador del usuario que se desea recuperar
     * @return {@link ResponseEntity} con un mensaje de confirmación y código de estado HTTP 200
     *         si la restauración es exitosa, o HTTP 404 si el usuario no se encuentra o no estaba borrado.
     */
    @PutMapping("/restaurar/{id}")
    @Operation(
            summary = "Restaurar un usuario borrado",
            description = "Permite restaurar un usuario previamente marcado como borrado.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Usuario restaurado correctamente"),
                    @ApiResponse(responseCode = "404", description = "Usuario no encontrado o no estaba borrado")
            }
    )
    public ResponseEntity<Map<String, String>> restaurarUsuario(@PathVariable int id) {
        logger.info("Iniciando restauración del usuario con ID: {}", id);

        boolean restaurado = usuarioService.restaurarUsuario(id);
        if (restaurado) {
            logger.info("Usuario restaurado exitosamente. ID: {}", id);
            return ResponseEntity.ok(Map.of("message", "Usuario restaurado correctamente"));
        } else {
            logger.warn("No se pudo restaurar el usuario. ID: {} - Usuario no encontrado o no estaba borrado", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "El usuario no fue encontrado o no estaba marcado como borrado"));
        }
    }

    /**
     * Modifica un usuario existente.
     * <p>
     * Este método maneja las solicitudes PUT para actualizar los datos de un usuario existente.
     * Realiza validaciones tanto automáticas (Bean Validation) como manuales (unicidad de email y apodo).
     * Solo permite actualizar usuarios que no estén marcados como borrados.
     * </p>
     *
     * @param id El identificador del usuario que se desea actualizar
     * @param nuevosDatos El DTO con los nuevos datos del usuario
     * @param result Resultado de la validación automática de Bean Validation
     * @return {@link ResponseEntity} con el usuario actualizado y código HTTP 200 si es exitoso,
     *         o un mapa de errores con código HTTP 400 si hay errores de validación,
     *         o HTTP 404 si el usuario no se encuentra.
     */
    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar un usuario existente",
            description = "Permite modificar los datos de un usuario que no esté marcado como borrado.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Usuario actualizado correctamente"),
                    @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
                    @ApiResponse(responseCode = "400", description = "Errores de validación o usuario marcado como borrado")
            }
    )
    public ResponseEntity<?> actualizarUsuario(
            @PathVariable int id,
            @Valid @RequestBody UpdateUsuarioDTO nuevosDatos,
            BindingResult result) {

        logger.info("Iniciando actualización del usuario con ID: {}", id);

        // 1. Validaciones anotadas en el DTO (NotBlank, Email, etc.)
        if (result.hasErrors()) {
            Map<String, String> errores = new HashMap<>();
            for (FieldError error : result.getFieldErrors()) {
                errores.put(error.getField(), error.getDefaultMessage());
            }
            logger.warn("Errores de validación al actualizar usuario ID {}: {}", id, errores);
            return ResponseEntity.badRequest().body(errores);
        }

        // 2. Validaciones personalizadas (unicidad, etc.)
        if (usuarioRepository.findAllByEmailAndBorradoFalse(nuevosDatos.getEmail())
                .stream().anyMatch(u -> u.getIdUsuario() != id)) {
            result.rejectValue("email", "error.email", "El email ya está en uso por otro usuario.");
            logger.warn("Email ya en uso al actualizar usuario ID {}: {}", id, nuevosDatos.getEmail());
        }

        if (usuarioRepository.findAllByApodoAndBorradoFalse(nuevosDatos.getApodo())
                .stream().anyMatch(u -> u.getIdUsuario() != id)) {
            result.rejectValue("apodo", "error.apodo", "El apodo ya está en uso por otro usuario.");
            logger.warn("Apodo ya en uso al actualizar usuario ID {}: {}", id, nuevosDatos.getApodo());
        }

        if (result.hasErrors()) {
            Map<String, String> errores = new HashMap<>();
            for (FieldError error : result.getFieldErrors()) {
                errores.put(error.getField(), error.getDefaultMessage());
            }
            return ResponseEntity.badRequest().body(errores);
        }

        try {
            Usuario actualizado = usuarioService.updateUsuario(id, nuevosDatos);
            logger.info("Usuario actualizado exitosamente. ID: {}, Apodo: {}", id, actualizado.getApodo());
            return ResponseEntity.ok(actualizado);
        } catch (Exception e) {
            logger.error("Error al actualizar usuario ID {}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error interno del servidor: " + e.getMessage()));
        }
    }

    /**
     * Valida un campo específico de usuario.
     * <p>
     * Este método permite validar un campo individual de usuario sin necesidad de enviar
     * todos los datos del formulario. Útil para validaciones en tiempo real en el frontend.
     * </p>
     *
     * @param campo Mapa que contiene el nombre del campo como clave y su valor
     * @return {@link ResponseEntity} con código HTTP 200 si la validación es exitosa,
     *         o un mapa de errores con código HTTP 400 si hay errores de validación.
     */
    @PostMapping("/validar-campo")
    @Operation(
            summary = "Validar un campo específico",
            description = "Permite validar un campo individual de usuario sin enviar todo el formulario.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Campo válido"),
                    @ApiResponse(responseCode = "400", description = "Campo inválido")
            }
    )
    public ResponseEntity<?> validarCampo(@RequestBody Map<String, Object> campo) {
        String nombreCampo = campo.keySet().iterator().next();
        Object valorCampo = campo.get(nombreCampo);

        logger.debug("Validando campo individual: {} = {}", nombreCampo, valorCampo);

        CrearUsuarioDTO crearUsuarioDTO = new CrearUsuarioDTO();

        switch (nombreCampo) {
            case "apodo" -> crearUsuarioDTO.setApodo(valorCampo.toString());
            case "nombre" -> crearUsuarioDTO.setNombre(valorCampo.toString());
            case "apellido" -> crearUsuarioDTO.setApellido(valorCampo.toString());
            case "email" -> crearUsuarioDTO.setEmail(valorCampo.toString());
            case "password" -> crearUsuarioDTO.setPassword(valorCampo.toString());
            case "telefono" -> crearUsuarioDTO.setTelefono(valorCampo.toString());
            case "rol" -> crearUsuarioDTO.setRol(Usuario.Rol.valueOf(valorCampo.toString()));
        }

        // Crear un BindingResult para hacer validaciones manuales
        BindingResult result = new BeanPropertyBindingResult(crearUsuarioDTO, "usuarioDTO");

        usuarioService.validarCampo(crearUsuarioDTO, nombreCampo, result);

        if (result.hasErrors()) {
            Map<String, String> errores = obtenerErrores(result);
            logger.warn("Error de validación en campo {}: {}", nombreCampo, errores);
            return ResponseEntity.badRequest().body(errores);
        }

        logger.debug("Campo {} validado exitosamente", nombreCampo);
        return ResponseEntity.ok().build();
    }

    /**
     * Valida todo el formulario de creación de usuario sin guardarlo.
     * <p>
     * Este método permite validar todos los campos del formulario de creación de usuario
     * sin persistir los datos. Útil para validaciones del lado del cliente.
     * </p>
     *
     * @param crearUsuarioDTO El DTO con todos los datos del usuario a validar
     * @param result Resultado de la validación automática de Bean Validation
     * @return {@link ResponseEntity} con código HTTP 200 si la validación es exitosa,
     *         o un mapa de errores con código HTTP 400 si hay errores de validación.
     */
    @PostMapping("/validar")
    @Operation(
            summary = "Validar formulario completo",
            description = "Permite validar todo el formulario de creación sin guardar los datos.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Formulario válido"),
                    @ApiResponse(responseCode = "400", description = "Errores de validación en el formulario")
            }
    )
    public ResponseEntity<?> validarFormulario(@Valid @RequestBody CrearUsuarioDTO crearUsuarioDTO, BindingResult result) {
        logger.debug("Validando formulario completo de usuario");

        if (result.hasErrors()) {
            Map<String, String> errores = obtenerErrores(result);
            logger.warn("Errores de validación en formulario completo: {}", errores);
            return ResponseEntity.badRequest().body(errores);
        }

        logger.debug("Formulario de usuario validado exitosamente");
        return ResponseEntity.ok().build();
    }

    /**
     * Extrae los errores de validación de un BindingResult y los convierte en un mapa.
     * <p>
     * Método auxiliar que procesa los errores de validación y los formatea
     * en un mapa donde la clave es el nombre del campo y el valor es el mensaje de error.
     * </p>
     *
     * @param result El BindingResult que contiene los errores de validación
     * @return Un mapa con los errores de validación formateados
     */
    private Map<String, String> obtenerErrores(BindingResult result) {
        Map<String, String> errores = new HashMap<>();
        for (FieldError error : result.getFieldErrors()) {
            errores.put(error.getField(), error.getDefaultMessage());
        }
        return errores;
    }
}