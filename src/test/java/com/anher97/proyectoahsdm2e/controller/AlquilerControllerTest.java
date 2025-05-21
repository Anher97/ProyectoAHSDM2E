//package com.anher97.proyectoahsdm2e.controller;
//
//import com.anher97.proyectoahsdm2e.entity.Alquiler;
//import com.anher97.proyectoahsdm2e.service.AlquilerService;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.MockitoAnnotations;
//import org.springframework.test.web.servlet.MockMvc;
//import org.springframework.test.web.servlet.setup.MockMvcBuilders;
//
//import java.time.LocalDate;
//import java.util.Collections;
//
//import static org.mockito.Mockito.*;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//public class AlquilerControllerTest {
//
//    @Mock
//    private AlquilerService alquilerService;
//
//    @InjectMocks
//    private AlquilerController alquilerController;
//
//    private MockMvc mockMvc;
//
//    @BeforeEach
//    public void setup() {
//        MockitoAnnotations.openMocks(this);
//        mockMvc = MockMvcBuilders.standaloneSetup(alquilerController).build();
//    }
//
//    @Test
//    public void realizarAlquiler_CorrectRequest_ShouldReturnCreated() throws Exception {
//        // Datos de prueba
//        Alquiler alquiler = new Alquiler();
//        alquiler.setIdAlquiler(1);
//        alquiler.setFechaInicio(LocalDate.now());
//        alquiler.setFechaFin(LocalDate.now().plusDays(7));
//
//        // Configurar el mock de AlquilerService
//        when(alquilerService.realizarAlquiler(anyInt(), anyInt(), any(), any())).thenReturn(alquiler);
//
//        // Realizar la solicitud POST
//        mockMvc.perform(post("/alquileres/realizar")
//                        .param("usuarioId", "1")
//                        .param("camionId", "2")
//                        .param("fechaInicio", "2025-04-07")
//                        .param("fechaFin", "2025-04-14"))
//                .andExpect(status().isCreated())
//                .andExpect(jsonPath("$.idAlquiler").value(1));
//
//        verify(alquilerService, times(1)).realizarAlquiler(anyInt(), anyInt(), any(), any());
//    }
//
//    @Test
//    public void obtenerAlquiler_ValidId_ShouldReturnOk() throws Exception {
//        Alquiler alquiler = new Alquiler();
//        alquiler.setIdAlquiler(1);
//
//        when(alquilerService.obtenerAlquiler(1)).thenReturn(alquiler);
//
//        mockMvc.perform(get("/alquileres/1"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.idAlquiler").value(1));
//
//        verify(alquilerService, times(1)).obtenerAlquiler(1);
//    }
//
//    @Test
//    public void obtenerAlquiler_InValidId_ShouldReturnNotFound() throws Exception {
//        when(alquilerService.obtenerAlquiler(1)).thenThrow(IllegalArgumentException.class);
//
//        mockMvc.perform(get("/alquileres/1"))
//                .andExpect(status().isNotFound());
//
//        verify(alquilerService, times(1)).obtenerAlquiler(1);
//    }
//
//    @Test
//    public void obtenerAlquileresPorUsuario_ValidUser_ShouldReturnOk() throws Exception {
//        Alquiler alquiler = new Alquiler();
//        alquiler.setIdAlquiler(1);
//
//        when(alquilerService.obtenerAlquileresPorUsuario(1)).thenReturn(Collections.singletonList(alquiler));
//
//        mockMvc.perform(get("/alquileres/usuario/1"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$[0].idAlquiler").value(1));
//
//        verify(alquilerService, times(1)).obtenerAlquileresPorUsuario(1);
//    }
//
//    @Test
//    public void cambiarEstadoAlquiler_ValidRequest_ShouldReturnOk() throws Exception {
//        Alquiler alquiler = new Alquiler();
////        alquiler.setIdAlquiler(1);
//
//        when(alquilerService.cambiarEstadoAlquiler(1, String.valueOf(Alquiler.Estado.CONFIRMADO)).thenReturn(alquiler);
//
//        mockMvc.perform(put("/alquileres/1/estado")
//                        .param("nuevoEstado", "CONFIRMADO"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.idAlquiler").value(1));
//
//        verify(alquilerService, times(1)).cambiarEstadoAlquiler(1, String.valueOf(Alquiler.Estado.CONFIRMADO));
//    }
//
//    @Test
//    public void cambiarEstadoAlquiler_InvalidRequest_ShouldReturnBadRequest() throws Exception {
//        when(alquilerService.cambiarEstadoAlquiler(1, "Confirmado")).thenThrow(IllegalArgumentException.class);
//
//        mockMvc.perform(put("/alquileres/1/estado")
//                        .param("nuevoEstado", "CONFIRMADO"))
//                .andExpect(status().isBadRequest());
//
//        verify(alquilerService, times(1)).cambiarEstado(1, String.valueOf(Alquiler.Estado.CONFIRMADO));
//    }
//}
