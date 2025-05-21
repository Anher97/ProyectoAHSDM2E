package com.anher97.proyectoahsdm2e.controller;

import com.anher97.proyectoahsdm2e.entity.Camion;
import com.anher97.proyectoahsdm2e.service.CamionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class CamionControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CamionService camionService;

    @InjectMocks
    private CamionController camionController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(camionController).build();
    }

    @Test
    void testGetCamionById() throws Exception {
        // Usamos el constructor adecuado para Camion, con los campos correctos
        Camion camion = new Camion("Marca1", "Modelo1", 2020, 100.0, true, "Descripción del ListaCamiones", null);
        camion.setIdCamion(1); // Asignamos el ID explícitamente

        // Simulamos el servicio para que devuelva el ListaCamiones con id 1
        when(camionService.getCamionById(1)).thenReturn(camion);

        // Realizamos la petición GET
        mockMvc.perform(get("/camiones/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idCamion").value(1))
                .andExpect(jsonPath("$.marca").value("Marca1"))
                .andExpect(jsonPath("$.modelo").value("Modelo1"))
                .andExpect(jsonPath("$.anio").value(2020))
                .andExpect(jsonPath("$.precioPorDia").value(100.0))
                .andExpect(jsonPath("$.disponibilidad").value(true))
                .andExpect(jsonPath("$.descripcion").value("Descripción del ListaCamiones"));

        verify(camionService, times(1)).getCamionById(1);
    }

    @Test
    void testGetCamionByIdNotFound() throws Exception {
        // Simulamos que no se encuentra el camión con id 99
        when(camionService.getCamionById(99)).thenReturn(null);

        mockMvc.perform(get("/camiones/99"))
                .andExpect(status().isNotFound());

        verify(camionService, times(1)).getCamionById(99);
    }

    @Test
    void testCreateCamion() throws Exception {
        // Creamos el camión con los datos correctos
        Camion camion = new Camion("Marca Nuevo", "Modelo Nuevo", 2023, 150.0, true, "Nuevo camión para pruebas", null);
        camion.setIdCamion(1); // Asignamos el ID explícitamente

        // Simulamos la respuesta del servicio de crear un camión
        when(camionService.saveCamion(any(Camion.class))).thenReturn(camion);

        // Realizamos la petición POST para crear el camión
        mockMvc.perform(post("/camiones/crear")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"marca\": \"Marca Nuevo\", \"modelo\": \"Modelo Nuevo\", \"anio\": 2023, \"precioPorDia\": 150.0, \"disponibilidad\": true, \"descripcion\": \"Nuevo camión para pruebas\"}"))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idCamion").value(1))
                .andExpect(jsonPath("$.marca").value("Marca Nuevo"))
                .andExpect(jsonPath("$.modelo").value("Modelo Nuevo"))
                .andExpect(jsonPath("$.anio").value(2023))
                .andExpect(jsonPath("$.precioPorDia").value(150.0))
                .andExpect(jsonPath("$.disponibilidad").value(true))
                .andExpect(jsonPath("$.descripcion").value("Nuevo camión para pruebas"));

        verify(camionService, times(1)).saveCamion(any(Camion.class));
    }

    @Test
    void testDeleteCamion() throws Exception {
        // Simulamos que el servicio elimina correctamente un camión
        doNothing().when(camionService).deleteCamion(1);

        mockMvc.perform(delete("/camiones/1"))
                .andExpect(status().isNoContent());

        verify(camionService, times(1)).deleteCamion(1);
    }
}
