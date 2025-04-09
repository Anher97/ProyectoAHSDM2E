package com.anher97.proyectoahsdm2e.controller;

import com.anher97.proyectoahsdm2e.entity.Usuario;
import com.anher97.proyectoahsdm2e.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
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
    public ResponseEntity<Usuario> getUsuarioById(@PathVariable("id") @Parameter(description = "ID del usuario") int id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInUser = authentication.getName();
        String loggedInUSerAuthority = authentication.getAuthorities().iterator().next().getAuthority();

        Usuario usuario = usuarioService.getUsuarioById(id);
        if (usuario != null) {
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
    public ResponseEntity<Optional<Usuario>> getUsuarioByEmail(@PathVariable("email") @Parameter(description = "Email del usuario") String email) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInUser = authentication.getName();

        Optional<Usuario> usuario = usuarioService.getUsuarioByEmail(email);
        if (usuario.isPresent()) {
            System.out.println("Usuario logueado: " + loggedInUser);
            return new ResponseEntity<>(usuario, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Crea un nuevo usuario.
     * <p>
     * Este método maneja las solicitudes POST para crear un nuevo usuario en el sistema.
     * Si la creación es exitosa, se retorna el usuario con un código de estado HTTP 201 (Created).
     * </p>
     *
     * @param usuario El objeto {@link Usuario} que se desea crear.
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
    public ResponseEntity<Usuario> createUsuario(@RequestBody @Parameter(description = "Datos del usuario a crear") Usuario usuario) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInUser = authentication.getName();
        authentication.getAuthorities().forEach(authority -> System.out.println("Rol: " + authority.getAuthority()));

        Usuario newUsuario = usuarioService.saveUsuario(usuario);
        System.out.println("Usuario logueado: " + loggedInUser);
        return new ResponseEntity<>(newUsuario, HttpStatus.CREATED);
    }

    /**
     * Elimina un usuario por su ID.
     * <p>
     * Este método maneja las solicitudes DELETE para eliminar un usuario mediante su identificador.
     * Si el usuario es eliminado correctamente, se retorna un código de estado HTTP 204 (No Content).
     * </p>
     *
     * @param id El identificador del usuario que se desea eliminar.
     * @return {@link ResponseEntity} con el código de estado HTTP 204 si la eliminación es exitosa.
     */
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar usuario por ID",
            description = "Este método permite eliminar un usuario del sistema utilizando su ID.",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Usuario eliminado"),
                    @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
            }
    )
    public ResponseEntity<Void> deleteUsuario(@PathVariable("id") @Parameter(description = "ID del usuario") int id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInUser = authentication.getName();

        usuarioService.deleteUsuario(id);
        System.out.println("Usuario logueado: " + loggedInUser);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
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
        Usuario usuario = usuarioService.getUsuarioByApodo(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return new ResponseEntity<>(usuario, HttpStatus.OK);
    }
}
