package com.anher97.proyectoahsdm2e.service;

import com.anher97.proyectoahsdm2e.dto.UsuarioDTO;
import com.anher97.proyectoahsdm2e.entity.Usuario;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;

import java.util.List;
import java.util.Optional;

public interface UsuarioService {
    Usuario fromDTO(UsuarioDTO dto);
    Optional<Usuario> getUsuarioById(int id);
    Usuario saveUsuario(Usuario usuario);
    String deleteUsuario(int id);
    List<Usuario> getUsuarioByApodo(String name);
    List<Usuario> getUsuarioByEmail(String email);
    List<Usuario> getAllUsuarios();
    List<Usuario> getAllUsuariosActivos();
    boolean restaurarUsuario(int id);
    Usuario updateUsuario(int id, @Valid UsuarioDTO nuevosDatos);
    Usuario getUsuarioActual(String apodo);
    boolean existePorApodo(String apodo);
    boolean existePorEmail(String email);
    void validarCampo(UsuarioDTO usuarioDTO, String nombreCampo, BindingResult result);
}
