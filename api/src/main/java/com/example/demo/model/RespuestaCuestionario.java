package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "respuesta_cuestionario",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_respuesta_cuestionario_pregunta", columnNames = {"id_cuestionario", "id_pregunta"}),
                @UniqueConstraint(name = "uq_respuesta_cuestionario_numero", columnNames = {"id_cuestionario", "numero"})
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RespuestaCuestionario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_respuesta_cuestionario")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cuestionario", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Cuestionario cuestionario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_pregunta", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Pregunta pregunta;

    @Column(name = "numero", nullable = false)
    private Integer numero;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_opcion_respuesta")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private OpcionRespuesta opcion;
}
