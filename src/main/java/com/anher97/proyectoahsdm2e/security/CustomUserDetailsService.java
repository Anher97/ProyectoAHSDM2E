package com.anher97.proyectoahsdm2e.security;

import com.anher97.proyectoahsdm2e.entity.Usuario;
import com.anher97.proyectoahsdm2e.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;

/**
 * Servicio personalizado que implementa la interfaz {@link UserDetailsService} de Spring Security.
 * Este servicio es responsable de cargar los detalles de usuario desde la base de datos para la autenticación.
 * La carga de usuario se realiza mediante el email o el apodo del usuario.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    /**
     * Carga un {@link UserDetails} a partir del nombre de usuario (apodo o email).
     *
     * Primero intenta cargar el usuario mediante el email proporcionado. Si no se encuentra,
     * intenta cargarlo mediante el apodo. Si no se encuentra el usuario, se lanza una excepción
     * {@link UsernameNotFoundException}.
     *
     * Asigna las autoridades necesarias (roles) al usuario para la autenticación.
     *
     * @param apodo El nombre de usuario (puede ser un email o un apodo).
     * @return El objeto {@link UserDetails} con la información del usuario para la autenticación.
     * @throws UsernameNotFoundException Si el usuario no se encuentra por el apodo o el email.
     */
    @Override
    public UserDetails loadUserByUsername(String apodo) throws UsernameNotFoundException {
        // Intentar buscar el usuario por su email
        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(apodo);

        if (usuarioOpt.isEmpty()) {
            // Si no se encuentra por email, intentar buscar por apodo
            usuarioOpt = usuarioRepository.findByApodo(apodo);
        }

        // Si no se encuentra el usuario por ningún medio, lanzar excepción
        Usuario usuario = usuarioOpt.orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        // ❗️Verificamos si está marcado como borrado
        if (usuario.isBorrado()) {
            throw new UsernameNotFoundException("El usuario ha sido dado de baja.");
        }
        // Crear una colección de autoridades (roles) para este usuario
        Collection<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + usuario.getRol()));  // Asignar el rol del usuario como autoridad

        // Construir el objeto UserDetails (User de Spring Security) con el apodo, contraseña y roles
        return User.builder()
                .username(usuario.getApodo())  // Usamos el apodo como nombre de usuario
                .password(usuario.getPassword())  // La contraseña (debería estar codificada)
                .authorities(authorities)  // Asignar las autoridades (roles)
                .build();
    }
}
