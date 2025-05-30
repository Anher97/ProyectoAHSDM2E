package com.anher97.proyectoahsdm2e.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Representa una valoración que un usuario realiza sobre un camión.
 * <p>
 * Contiene el comentario y la puntuación otorgada, vinculada a un usuario y a un camión específicos.
 * </p>
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "valoraciones")
public class Valoracion {

    /**
     * Identificador único de la valoración.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_valoracion")
    private int idValoracion;

    /**
     * Camión al que se le asigna la valoración.
     */
    @ManyToOne
    @JoinColumn(name = "id_camion")
    private Camion camion;

    /**
     * Usuario que realiza la valoración.
     */
    @ManyToOne
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    /**
     * Comentario textual de la valoración (opcional).
     */
    @Column(name = "comentario")
    private String comentario;

    /**
     * Puntuación numérica otorgada al camión.
     * Valor esperado entre 1 y 5, inclusive.
     */
    @Column(name = "puntuacion", nullable = false)
    private int puntuacion;

    /**
     * Constructor sin idValoracion, para crear una valoración con los datos esenciales.
     *
     * @param camion    Camión valorado.
     * @param usuario   Usuario que valora.
     * @param comentario Comentario del usuario.
     * @param puntuacion Puntuación numérica.
     */
    public Valoracion(Camion camion, Usuario usuario, String comentario, int puntuacion) {
        this.camion = camion;
        this.usuario = usuario;
        this.comentario = comentario;
        this.puntuacion = puntuacion;
    }
}
