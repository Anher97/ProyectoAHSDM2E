package com.anher97.proyectoahsdm2e.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "alquileres")
public class Alquiler {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_alquiler")
    private int idAlquiler;

    @ManyToOne
    @JsonBackReference
    @JoinColumn(name = "id_usuario", foreignKey = @ForeignKey(name = "fk_alquiler_usuario", foreignKeyDefinition = "FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON DELETE SET NULL"))
    private Usuario usuario;

    @ManyToOne
    @JsonBackReference
    @JoinColumn(name = "id_camion",foreignKey = @ForeignKey(name = "fk_alquiler_camion", foreignKeyDefinition = "FOREIGN KEY (id_camion) REFERENCES camiones(id_camion) ON DELETE SET NULL"))
    private Camion camion;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Column(name = "total", nullable = false)
    private double total;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private Estado estado;

    // Enum para los estados
    public enum Estado {
        PENDIENTE, CONFIRMADO, FINALIZADO
    }

    // Constructor con parámetros
    public Alquiler(Usuario usuario, Camion camion, LocalDate fechaInicio, LocalDate fechaFin, double total, Estado estado) {
        this.usuario = usuario;
        this.camion = camion;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.total = total;
        this.estado = estado;
    }


}
