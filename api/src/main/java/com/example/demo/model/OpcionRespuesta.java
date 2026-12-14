package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;

/** Opción de respuesta de una {@link Pregunta}, con su puntaje y posición. */
@Entity
@Table(name = "opcion_respuesta")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OpcionRespuesta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_opcion_respuesta")
    private Long id;

    @Column(name = "texto", nullable = false, length = 500)
    private String texto;

    @Column(name = "puntaje", nullable = false)
    private Double puntaje;

    @Column(name = "orden", nullable = false)
    private Integer orden;

    @Column(name = "activo", nullable = false)
    @Builder.Default
    private Boolean activo = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_pregunta", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Pregunta pregunta;
}
