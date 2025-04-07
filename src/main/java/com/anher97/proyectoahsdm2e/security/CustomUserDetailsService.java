package com.anher97.proyectoahsdm2e.security;

import com.anher97.proyectoahsdm2e.entity.Usuario;
import com.anher97.proyectoahsdm2e.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Primero intentamos buscar el usuario por email
        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(username);

        if (usuarioOpt.isEmpty()) {
            // Si no encontramos por email, buscamos por nombre
            usuarioOpt = usuarioRepository.findByNombre(username);
        }

        Usuario usuario = usuarioOpt.orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        // Aquí construimos el objeto UserDetails
        return User.builder()
                .username(usuario.getEmail())  // Usamos el email como username
                .password(usuario.getPassword())  // Contraseña codificada
                .roles(usuario.getRol().name())  // Rol (como String)
                .build();
    }
}
