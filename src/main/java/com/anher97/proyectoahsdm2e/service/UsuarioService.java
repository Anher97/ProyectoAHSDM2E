package com.anher97.proyectoahsdm2e.service;

import com.anher97.proyectoahsdm2e.dto.CrearUsuarioDTO;
import com.anher97.proyectoahsdm2e.dto.UpdateUsuarioDTO;
import com.anher97.proyectoahsdm2e.entity.Usuario;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;

import java.util.List;
import java.util.Optional;

public interface UsuarioService {
    Usuario fromDTO(CrearUsuarioDTO dto);
    Optional<Usuario> getUsuarioById(int id);
    Usuario saveUsuario(Usuario usuario);
    String deleteUsuario(int id);
    Optional<Usuario> getUsuarioByApodo(String name);
    List<Usuario> getUsuarioByEmail(String email);
    List<Usuario> getAllUsuarios();
    List<Usuario> getAllUsuariosActivos();
    boolean restaurarUsuario(int id);
    Usuario updateUsuario(int id, @Valid UpdateUsuarioDTO nuevosDatos);
    Usuario getUsuarioActual(String apodo);
    boolean existePorApodo(String apodo);
    boolean existePorEmail(String email);
    void validarCampo(CrearUsuarioDTO crearUsuarioDTO, String nombreCampo, BindingResult result);
}
