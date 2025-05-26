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
 */
@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios", description = "API para gestionar los usuarios del sistema")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;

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
     * @param crearUsuarioDTO El objeto {@link Usuario} que se desea crear.
     * @return {@link ResponseEntity} con el usuario creado y el código de estado HTTP 201.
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
        if (result.hasErrors()) {
            Map<String, String> errores = obtenerErrores(result);
            return ResponseEntity.badRequest().body(errores);
        }

        // Validación manual para teléfono:
        BindingResult telefonoResult = new org.springframework.validation.BeanPropertyBindingResult(crearUsuarioDTO, "crearUsuarioDTO");
        usuarioService.validarCampo(crearUsuarioDTO, "telefono", telefonoResult);
        if (telefonoResult.hasErrors()) {
            Map<String, String> erroresTelefono = obtenerErrores(telefonoResult);
            return ResponseEntity.badRequest().body(erroresTelefono);
        }

        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String loggedInUser = authentication.getName();

            Usuario usuario = usuarioService.fromDTO(crearUsuarioDTO);
            Usuario newUsuario = usuarioService.saveUsuario(usuario);

            System.out.println("Usuario logueado: " + loggedInUser);
            System.out.println("Teléfono a validar/persistir: '" + newUsuario.getTelefono() + "'");

            return ResponseEntity.status(HttpStatus.CREATED).body("Usuario creado correctamente");

        } catch (Exception e) {
            e.printStackTrace();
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
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInUser = authentication.getName();
        String loggedInUSerAuthority = authentication.getAuthorities().iterator().next().getAuthority();

        Optional<Usuario> usuario = usuarioService.getUsuarioById(id);
        if (usuario.isPresent()) {
            // Comprobación de usuario logueado. TODO Borrar cuando no sea necesario la comprobación
            System.out.println("Usuario logueado: " + loggedInUser);
            System.out.println("Rol del usuario logueado: " + loggedInUSerAuthority);
            return new ResponseEntity<>(usuario, HttpStatus.OK);
        } else {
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
     * @return {@link ResponseEntity} con el usuario solicitado o HTTP 404 si no se encuentra.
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
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInUser = authentication.getName();

        List<Usuario> usuarios = usuarioService.getUsuarioByEmail(email);
        if (!usuarios.isEmpty()) {
            System.out.println("Usuario logueado: " + loggedInUser);
            return new ResponseEntity<>(usuarios, HttpStatus.OK);
        } else {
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
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInUser = authentication.getName();

        Optional<Usuario> usuarios = usuarioService.getUsuarioByApodo(apodo);
        if (!usuarios.isEmpty()) {
            System.out.println("Usuario logueado: " + loggedInUser);
            return new ResponseEntity<>(usuarios, HttpStatus.OK);
        } else {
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
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInUser = authentication.getName();

        List<Usuario> usuarios = usuarioService.getAllUsuarios();
        if (usuarios.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        System.out.println("Usuario logueado: " + loggedInUser);
        return new ResponseEntity<>(usuarios, HttpStatus.OK);
    }

    /**
     * Obtiene todos los usuarios activos.
     * <p>
     * Este método maneja las solicitudes GET para obtener una lista de todos los usuarios no borradosen el sistema.
     * Si la lista de usuarios está vacía, se retorna HTTP 204 (No Content), de lo contrario, se retorna HTTP 200 (OK).
     * </p>
     *
     * @return {@link ResponseEntity} con la lista de usuarios o HTTP 204 si no hay usuarios.
     */
    @GetMapping
    @Operation(
            summary = "Obtener todos los usuarios",
            description = "Este método permite obtener todos los usuarios del sistema.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Usuarios encontrados"),
                    @ApiResponse(responseCode = "204", description = "No hay usuarios")
            }
    )
    public ResponseEntity<List<Usuario>> getAllUsuariosActivos() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInUser = authentication.getName();

        List<Usuario> usuarios = usuarioService.getAllUsuariosActivos();
        if (usuarios.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        System.out.println("Usuario logueado: " + loggedInUser);
        return new ResponseEntity<>(usuarios, HttpStatus.OK);
    }
    /**
     * Obtiene el usuario actual que está autenticado.
     * <p>
     * Este método maneja las solicitudes GET para obtener los datos del usuario actualmente autenticado en el sistema.
     * Solo un usuario con el rol adecuado (ROLE_ADMINISTRADOR) puede acceder a este método.
     * </p>
     *
     * @return {@link ResponseEntity} con el usuario actual o HTTP 404 si el usuario no se encuentra.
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
        Usuario usuario = usuarioService.getUsuarioActual(username);

        Map<String, String> userDetails = new HashMap<>();
        userDetails.put("apodo", usuario.getApodo());
        userDetails.put("rol", usuario.getRol().toString());

        return ResponseEntity.ok(userDetails);
    }

    /**
     * Elimina un usuario por su ID.
     * <p>
     * Este método maneja las solicitudes DELETE para eliminar un usuario mediante su identificador.
     * Si el usuario es eliminado correctamente, se retorna un código de estado HTTP 204 (No Content).
     * </p>
     *
     * @param id El identificador del usuario que se desea eliminar.
     * @return {@link ResponseEntity} con el código de estado HTTP 200 si la eliminación es exitosa.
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
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInUser = authentication.getName();

        String mensaje = usuarioService.deleteUsuario(id);
        System.out.println("Usuario logueado: " + loggedInUser);
        return ResponseEntity.ok(Map.of("message", mensaje));
    }


    /**
     * Restaura un usuario borrado por su ID.
     * <p>
     * Este método maneja las solicitudes DELETE para eliminar un usuario mediante su identificador.
     * Si el usuario es eliminado correctamente, se retorna un código de estado HTTP 204 (No Content).
     * </p>
     *
     * @param id El identificador del usuario que se desea recuperar
     * @return {@link ResponseEntity} con el código de estado HTTP 200 si la eliminación es exitosa.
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
        boolean restaurado = usuarioService.restaurarUsuario(id);
        if (restaurado) {
            return ResponseEntity.ok(Map.of("message", "Usuario restaurado correctamente"));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "El usuario no fue encontrado o no estaba marcado como borrado"));
        }
    }

    /**
     * Modifica un usuario.
     *
     * <p>
     *  Este método recoge el id del usuario a modificar con los nuevos datos y   devuelve un código de estado y mensaje según el resultado.
     * </p>
     *
     * @param id
     * @param nuevosDatos
     * @return
     */
    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar un usuario existente",
            description = "Permite modificar los datos de un usuario que no esté marcado como borrado.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Usuario actualizado correctamente"),
                    @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
                    @ApiResponse(responseCode = "400", description = "El usuario está marcado como borrado")
            }
    )
    public ResponseEntity<?> actualizarUsuario(
            @PathVariable int id,
            @Valid @RequestBody UpdateUsuarioDTO nuevosDatos,
            BindingResult result) {

        // 1. Validaciones anotadas en el DTO (NotBlank, Email, etc.)
        if (result.hasErrors()) {
            Map<String, String> errores = new HashMap<>();
            for (FieldError error : result.getFieldErrors()) {
                errores.put(error.getField(), error.getDefaultMessage());
            }
            return ResponseEntity.badRequest().body(errores);
        }

        // 2. Validaciones personalizadas (unicidad, etc.)
        if (usuarioRepository.findAllByEmailAndBorradoFalse(nuevosDatos.getEmail())
                .stream().anyMatch(u -> u.getIdUsuario() != id)) {
            result.rejectValue("email", "error.email", "El email ya está en uso por otro usuario.");
        }

        if (usuarioRepository.findAllByApodoAndBorradoFalse(nuevosDatos.getApodo())
                .stream().anyMatch(u -> u.getIdUsuario() != id)) {
            result.rejectValue("apodo", "error.apodo", "El apodo ya está en uso por otro usuario.");
        }

        if (result.hasErrors()) {
            Map<String, String> errores = new HashMap<>();
            for (FieldError error : result.getFieldErrors()) {
                errores.put(error.getField(), error.getDefaultMessage());
            }
            return ResponseEntity.badRequest().body(errores);
        }

        Usuario actualizado = usuarioService.updateUsuario(id, nuevosDatos);
        return ResponseEntity.ok(actualizado);
    }


    @PostMapping("/validar-campo")
    public ResponseEntity<?> validarCampo(@RequestBody Map<String, Object> campo) {
        String nombreCampo = campo.keySet().iterator().next();
        Object valorCampo = campo.get(nombreCampo);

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
            return ResponseEntity.badRequest().body(errores);
        }

        return ResponseEntity.ok().build();
    }


    // Endpoint para validar todo el formulario sin guardar
    @PostMapping("/validar")
    public ResponseEntity<?> validarFormulario(@Valid @RequestBody CrearUsuarioDTO crearUsuarioDTO, BindingResult result) {
        if (result.hasErrors()) {
            Map<String, String> errores = obtenerErrores(result);
            return ResponseEntity.badRequest().body(errores);
        }

        return ResponseEntity.ok().build();
    }

    private Map<String, String> obtenerErrores(BindingResult result) {
        Map<String, String> errores = new HashMap<>();
        for (FieldError error : result.getFieldErrors()) {
            errores.put(error.getField(), error.getDefaultMessage());
        }
        return errores;
    }
}
