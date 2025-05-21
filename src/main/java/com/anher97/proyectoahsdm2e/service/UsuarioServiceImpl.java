package com.anher97.proyectoahsdm2e.service;

import com.anher97.proyectoahsdm2e.dto.CrearUsuarioDTO;
import com.anher97.proyectoahsdm2e.dto.UpdateUsuarioDTO;
import com.anher97.proyectoahsdm2e.entity.Usuario;
import com.anher97.proyectoahsdm2e.exception.RegistroBorradoException;
import com.anher97.proyectoahsdm2e.repository.UsuarioRepository;
import com.anher97.proyectoahsdm2e.validator.StrongPasswordValidator;
import com.anher97.proyectoahsdm2e.validator.UniqueApodoValidator;
import com.anher97.proyectoahsdm2e.validator.UniqueEmailValidator;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Servicio encargado de gestionar las operaciones relacionadas con los usuarios.
 * Este servicio permite obtener, guardar, eliminar y listar usuarios.
 */
@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;

    private final PasswordEncoder passwordEncoder;

    private final UniqueApodoValidator uniqueApodoValidator;

    private final UniqueEmailValidator uniqueEmailValidator;

    private final StrongPasswordValidator strongPasswordValidator;

    private final MessageSource messageSource;

    private final Validator validator;



    /**
     * Constructor que inyecta el repositorio de usuarios necesario para el servicio.
     *
     * @param usuarioRepository El repositorio de usuarios.
     */
    @Autowired
    public UsuarioServiceImpl(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, UniqueApodoValidator uniqueApodoValidator, UniqueEmailValidator uniqueEmailValidator, StrongPasswordValidator strongPasswordValidator, MessageSource messageSource, Validator validator) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.uniqueApodoValidator = uniqueApodoValidator;
        this.uniqueEmailValidator = uniqueEmailValidator;
        this.strongPasswordValidator = strongPasswordValidator;
        this.messageSource = messageSource;
        this.validator = validator;
    }

    public Usuario fromDTO(CrearUsuarioDTO dto) {
        return new Usuario(
                dto.getApodo(),
                dto.getNombre(),
                dto.getApellido(),
                dto.getEmail(),
                dto.getTelefono(),
                dto.getPassword(),
                dto.getRol()
        );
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
     * Guarda un nuevo usuario en el repositorio o actualiza uno existente.
     *
     * @param usuario El usuario a guardar o actualizar.
     * @return El usuario guardado o actualizado.
     */
    public Usuario saveUsuario(Usuario usuario) {
        // Verificar si ya existe un usuario activo con el mismo email
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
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
     * Obtiene un usuario por su apodo.
     *
     * <p>
     * Si el usuario está borrado, se lanza una excepción {@link RegistroBorradoException}.
     * </p>
     *
     * @param apodo El apodo del usuario.
     * @return Un objeto {@link Optional} que puede contener el usuario encontrado o estar vacío si no se encuentra.
     */
    public Optional<Usuario> getUsuarioByApodo(String apodo) {
        return usuarioRepository.findByApodo(apodo);
//                .filter(usuario -> !usuario.isBorrado());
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
    public List<Usuario> getUsuarioByEmail(String email) {
        List<Usuario> usuarios = usuarioRepository.findAll().stream()
                .filter(usuario -> usuario.getEmail().equals(email))
                .toList();

        if (usuarios.isEmpty()) {
            throw new RegistroBorradoException("El usuario con email " + email + " no existe o ha sido borrado.");
        }
        return usuarios;
    }

    /**
     * Obtiene una lista de todos los usuarios registrados en el repositorio.
     *
     * @return Una lista de todos los usuarios.
     */
    public List<Usuario> getAllUsuarios() {
        return usuarioRepository.findAll()
                .stream()
                .toList();
    }

    /**
     * Obtiene una lista de todos los usuarios registrados en el repositorio que no hayan sido borrados.
     *
     * @return Una lista de todos los usuarios.
     */
    public List<Usuario> getAllUsuariosActivos() {
        return usuarioRepository.findAll()
                .stream()
                .filter(usuario -> !usuario.isBorrado()) // Filtrar usuarios borrados
                .toList();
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

            boolean emailDuplicado = usuarioRepository.findAllByEmailAndBorradoFalse(usuario.getEmail())
                    .stream().anyMatch(u -> u.getIdUsuario() != usuario.getIdUsuario());

            boolean apodoDuplicado = usuarioRepository.findAllByApodoAndBorradoFalse(usuario.getApodo())
                    .stream().anyMatch(u -> u.getIdUsuario() != usuario.getIdUsuario());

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
    public Usuario updateUsuario(int id, @Valid UpdateUsuarioDTO nuevosDatos) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(id);

        if (usuarioOpt.isPresent()) {
            Usuario existente = usuarioOpt.get();

            if (existente.isBorrado()) {
                return null; // No se actualiza un usuario borrado
            }

            boolean emailDuplicado = usuarioRepository.findAllByEmailAndBorradoFalse(nuevosDatos.getEmail())
                    .stream().anyMatch(u -> u.getIdUsuario() != id);

            if (emailDuplicado) {
                throw new IllegalArgumentException("El email ya está en uso por otro usuario.");
            }

            boolean apodoDuplicado = usuarioRepository.findAllByApodoAndBorradoFalse(nuevosDatos.getApodo())
                    .stream().anyMatch(u -> u.getIdUsuario() != id);

            if (apodoDuplicado) {
                throw new IllegalArgumentException("El apodo ya está en uso por otro usuario.");
            }

            existente.setNombre(nuevosDatos.getNombre());
            existente.setApellido(nuevosDatos.getApellido());
            if (nuevosDatos.getPassword() != null && !nuevosDatos.getPassword().isEmpty()) {
                existente.setPassword(passwordEncoder.encode(nuevosDatos.getPassword()));
            }
            existente.setEmail(nuevosDatos.getEmail());
            existente.setApodo(nuevosDatos.getApodo());
            existente.setTelefono(nuevosDatos.getTelefono());
            existente.setRol(nuevosDatos.getRol());

            return usuarioRepository.save(existente);
        }

        return null;
    }

    public Usuario getUsuarioActual(String apodo) {
        return usuarioRepository.findByApodo(apodo)
                .filter(usuario -> !usuario.isBorrado())
                .orElseThrow(() -> new RegistroBorradoException("El usuario autenticado ha sido borrado o no existe."));
    }


    public boolean existePorApodo(String apodo) {
        return usuarioRepository.existsByApodo(apodo);
    }

    public boolean existePorEmail(String email) {
        return usuarioRepository.existsByEmail(email);
    }

    // Nuevo método para validar un campo específico
    public void validarCampo(CrearUsuarioDTO crearUsuarioDTO, String nombreCampo, BindingResult result) {
        // Validar según el tipo de campo
        switch (nombreCampo) {
            case "apodo" -> {
                if (crearUsuarioDTO.getApodo() == null || crearUsuarioDTO.getApodo().trim().isEmpty()) {
                    result.addError(new FieldError("usuarioDTO", "apodo",
                            messageSource.getMessage("usuario.apodo.required", null, Locale.getDefault())));
                } else if (!uniqueApodoValidator.isValid(crearUsuarioDTO.getApodo(), null)) {
                    result.addError(new FieldError("usuarioDTO", "apodo",
                            messageSource.getMessage("usuario.apodo.unique", null, Locale.getDefault())));
                }
            }
            case "nombre" -> {
                if (crearUsuarioDTO.getNombre() == null || crearUsuarioDTO.getNombre().trim().isEmpty()) {
                    result.addError(new FieldError("usuarioDTO", "nombre",
                            messageSource.getMessage("usuario.nombre.required", null, Locale.getDefault())));
                }
            }
            case "apellido" -> {
                if (crearUsuarioDTO.getApellido() == null || crearUsuarioDTO.getApellido().trim().isEmpty()) {
                    result.addError(new FieldError("usuarioDTO", "apellido",
                            messageSource.getMessage("usuario.apellido.required", null, Locale.getDefault())));
                }
            }
            case "email" -> {
                if (crearUsuarioDTO.getEmail() == null || crearUsuarioDTO.getEmail().trim().isEmpty()) {
                    result.addError(new FieldError("usuarioDTO", "email",
                            messageSource.getMessage("usuario.email.required", null, Locale.getDefault())));
                } else if (!crearUsuarioDTO.getEmail().matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
                    result.addError(new FieldError("usuarioDTO", "email",
                            messageSource.getMessage("usuario.email.invalid", null, Locale.getDefault())));
                } else if (!uniqueEmailValidator.isValid(crearUsuarioDTO.getEmail(), null)) {
                    result.addError(new FieldError("usuarioDTO", "email",
                            messageSource.getMessage("usuario.email.unique", null, Locale.getDefault())));
                }
            }
            case "password" -> {
                if (crearUsuarioDTO.getPassword() == null || crearUsuarioDTO.getPassword().trim().isEmpty()) {
                    result.addError(new FieldError("usuarioDTO", "password",
                            messageSource.getMessage("usuario.password.required", null, Locale.getDefault())));
                } else if (!strongPasswordValidator.isValid(crearUsuarioDTO.getPassword(), null)) {
                    result.addError(new FieldError("usuarioDTO", "password",
                            messageSource.getMessage("usuario.password.weak", null, Locale.getDefault())));
                }
            }
            case "telefono" -> {
                if (crearUsuarioDTO.getTelefono() == null || crearUsuarioDTO.getTelefono().trim().isEmpty()) {
                    result.addError(new FieldError("usuarioDTO", "telefono",
                            messageSource.getMessage("usuario.telefono.required", null, Locale.getDefault())));
                } else if (!crearUsuarioDTO.getTelefono().matches("^\\+?[0-9]{7,15}$")) {
                    result.addError(new FieldError("usuarioDTO", "telefono",
                            messageSource.getMessage("usuario.telefono.invalid", null, Locale.getDefault())));
                }
            }
            // Rol no tiene validaciones específicas en tu DTO más allá de no ser nulo
        }
    }
}
