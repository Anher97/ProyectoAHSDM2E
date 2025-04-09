package com.anher97.proyectoahsdm2e.controller;

import com.anher97.proyectoahsdm2e.entity.Usuario;
import com.anher97.proyectoahsdm2e.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class UsuarioControllerTest {

    @Mock
    private UsuarioService usuarioService;

    @InjectMocks
    private UsuarioController usuarioController;

    private Usuario usuario;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        usuario = new Usuario("Prueba", "Prueba" ,"Prueba", "juan@email.com", "password", Usuario.Rol.CLIENTE);
    }

    @Test
    void testGetUsuarioById_UsuarioExistente() {
        // Arrange
        when(usuarioService.getUsuarioById(1)).thenReturn(Optional.ofNullable(usuario));

        // Act
        ResponseEntity<Optional<Usuario>> response = usuarioController.getUsuarioById(1);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(usuario, response.getBody());
    }

    @Test
    void testGetUsuarioById_UsuarioNoExistente() {
        // Arrange
        when(usuarioService.getUsuarioById(2)).thenReturn(null);

        // Act
        ResponseEntity<Optional<Usuario>> response = usuarioController.getUsuarioById(2);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testGetUsuarioByEmail_UsuarioExistente() {
        // Arrange
        when(usuarioService.getUsuarioByEmail("juan@email.com")).thenReturn(Optional.ofNullable(usuario));

        // Act
        ResponseEntity<Optional<Usuario>> response = usuarioController.getUsuarioByEmail("juan@email.com");

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(usuario, response.getBody());
    }

    @Test
    void testGetUsuarioByEmail_UsuarioNoExistente() {
        // Arrange
        when(usuarioService.getUsuarioByEmail("noexistente@email.com")).thenReturn(null);

        // Act
        ResponseEntity<Optional<Usuario>> response = usuarioController.getUsuarioByEmail("noexistente@email.com");

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testCreateUsuario() {
        // Arrange
        Usuario nuevoUsuario = new Usuario("Prueba", "Prueba" ,"Prueba", "juan@email.com", "password", Usuario.Rol.CLIENTE);
        when(usuarioService.saveUsuario(nuevoUsuario)).thenReturn(nuevoUsuario);

        // Act
        ResponseEntity<Usuario> response = (ResponseEntity<Usuario>) usuarioController.createUsuario(nuevoUsuario);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(nuevoUsuario, response.getBody());
    }

    @Test
    void testDeleteUsuario() {
        // Arrange
        doNothing().when(usuarioService).deleteUsuario(1);

        // Act
        ResponseEntity<Map<String, String>> response = usuarioController.deleteUsuario(1);

        // Assert
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }
}
