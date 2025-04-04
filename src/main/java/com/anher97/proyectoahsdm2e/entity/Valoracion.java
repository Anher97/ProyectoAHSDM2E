package com.anher97.proyectoahsdm2e.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "valoraciones")
public class Valoracion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_valoracion")
    private int idValoracion;

    @ManyToOne
    @JoinColumn(name = "id_camion", nullable = false)
    private Camion camion;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Column(name = "comentario")
    private String comentario;

    @Column(name = "puntuacion", nullable = false)
    private int puntuacion; // De 1 a 5, por ejemplo

    public Valoracion(Camion camion, Usuario usuario, String comentario, int puntuacion) {
        this.camion = camion;
        this.usuario = usuario;
        this.comentario = comentario;
        this.puntuacion = puntuacion;
    }
}
