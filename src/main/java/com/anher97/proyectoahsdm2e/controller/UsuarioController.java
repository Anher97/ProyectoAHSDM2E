package com.anher97.proyectoahsdm2e.controller;

import com.anher97.proyectoahsdm2e.dto.UsuarioDTO;
import com.anher97.proyectoahsdm2e.entity.Usuario;
import com.anher97.proyectoahsdm2e.exception.RegistroBorradoException;
import com.anher97.proyectoahsdm2e.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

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

    /**
     * Crea un nuevo usuario.
     * <p>
     * Este método maneja las solicitudes POST para crear un nuevo usuario en el sistema.
     * Si la creación es exitosa, se retorna el usuario con un código de estado HTTP 201 (Created).
     * </p>
     *
     * @param usuarioDTO El objeto {@link Usuario} que se desea crear.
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
    public ResponseEntity<?> createUsuario(@Valid @RequestBody UsuarioDTO usuarioDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInUser = authentication.getName();
        // Convertir DTO en entidad
        Usuario usuario = usuarioService.fromDTO(usuarioDTO);


        Usuario newUsuario = usuarioService.saveUsuario(usuario);
        System.out.println("Usuario logueado: " + loggedInUser);
        return new ResponseEntity<>(newUsuario, HttpStatus.CREATED);
    }


    @Autowired
    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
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
        if (usuario != null) {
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
    public ResponseEntity<List<Usuario>> getUsuarioByApodo(@PathVariable("apodo") @Parameter(description = "Apodo del usuario") String apodo) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInUser = authentication.getName();

        List<Usuario> usuarios = usuarioService.getUsuarioByApodo(apodo);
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
    @GetMapping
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
     * Obtiene el usuario actual que está autenticado.
     * <p>
     * Este método maneja las solicitudes GET para obtener los datos del usuario actualmente autenticado en el sistema.
     * Solo un usuario con el rol adecuado (ROLE_ADMINISTRADOR) puede acceder a este método.
     * </p>
     *
     * @param authentication El objeto de autenticación que contiene la información del usuario logueado.
     * @return {@link ResponseEntity} con el usuario actual o HTTP 404 si el usuario no se encuentra.
     */
    @PreAuthorize("hasRole('ADMINISTRADOR') or hasRole('USUARIO')")
    @GetMapping("/actual")
    @Operation(
            summary = "Obtener el usuario autenticado",
            description = "Este método permite obtener el usuario actualmente autenticado en el sistema.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
                    @ApiResponse(responseCode = "403", description = "Acceso denegado")
            }
    )
    public ResponseEntity<Usuario> getUsuarioActual(Authentication authentication) {
        Usuario usuario = usuarioService.getUsuarioActual(authentication.getName());
        return new ResponseEntity<>(usuario, HttpStatus.OK);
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
    public ResponseEntity<?> updateUsuario(
            @PathVariable("id") @Parameter(description = "ID del usuario a actualizar") int id,
            @Valid @RequestBody @Parameter(description = "Datos actualizados del usuario") UsuarioDTO nuevosDatos) {

        Usuario actualizado = usuarioService.updateUsuario(id, nuevosDatos);

        if (actualizado == null) {
            Optional<Usuario> usuarioExistente = usuarioService.getUsuarioById(id);
            if (usuarioExistente.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Usuario no encontrado"));
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("message", "El usuario está marcado como borrado y no puede ser actualizado"));
            }
        }

        return ResponseEntity.ok(actualizado);
    }

}
