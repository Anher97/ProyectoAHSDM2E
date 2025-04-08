package com.anher97.proyectoahsdm2e.controller;

import com.anher97.proyectoahsdm2e.entity.Camion;
import com.anher97.proyectoahsdm2e.entity.Usuario;
import com.anher97.proyectoahsdm2e.entity.Valoracion;
import com.anher97.proyectoahsdm2e.service.ValoracionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class ValoracionControllerTest {

    @Mock
    private ValoracionService valoracionService;

    @InjectMocks
    private ValoracionController valoracionController;

    private Camion camion;
    private Usuario usuario;
    private Valoracion valoracion;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Usamos el constructor actualizado de Camion
        camion = new Camion("Marca", "Modelo", 2022, 150.0, true, "Camión de carga pesada");
        usuario = new Usuario(1, "Prueba", "Prueba" ,"Prueba", "juan@email.com", "password", Usuario.Rol.ROLE_CLIENTE, null, null);
        valoracion = new Valoracion(camion, usuario, "Buen camión", 4);
    }

    @Test
    void testCrearValoracion() {
        // Arrange
        when(valoracionService.crearValoracion(1, 1, "Buen camión", 4)).thenReturn(valoracion);

        // Act
        ResponseEntity<Valoracion> response = valoracionController.crearValoracion(1, 1, "Buen camión", 4);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(valoracion, response.getBody());
    }

    @Test
    void testCrearValoracion_Error() {
        // Arrange
        when(valoracionService.crearValoracion(1, 1, "Buen camión", 10)).thenThrow(IllegalArgumentException.class);

        // Act
        ResponseEntity<Valoracion> response = valoracionController.crearValoracion(1, 1, "Buen camión", 10);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void testObtenerValoracionesDeCamion() {
        // Arrange
        List<Valoracion> valoraciones = Collections.singletonList(valoracion);
        when(valoracionService.obtenerValoracionesDeCamion(1)).thenReturn(valoraciones);

        // Act
        ResponseEntity<List<Valoracion>> response = valoracionController.obtenerValoracionesDeCamion(1);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(valoraciones, response.getBody());
    }

    @Test
    void testObtenerValoracionesDeCamion_Vacio() {
        // Arrange
        when(valoracionService.obtenerValoracionesDeCamion(1)).thenReturn(Collections.emptyList());

        // Act
        ResponseEntity<List<Valoracion>> response = valoracionController.obtenerValoracionesDeCamion(1);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
}
