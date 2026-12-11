package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "cuestionario")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cuestionario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cuestionario")
    private Long id;

    @Column(name = "cant_preguntas_por_factor", nullable = false)
    @Builder.Default
    private Integer cantPreguntasPorFactor = 2;

    @Column(name = "cant_preguntas_por_bloque", nullable = false)
    @Builder.Default
    private Integer cantPreguntasPorBloque = 5;

    @Column(name = "fecha_inicio")
    private LocalDateTime fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDateTime fechaFin;

    @Column(name = "ultimo_ingreso")
    private LocalDateTime ultimoIngreso;

    @Column(name = "fecha_cambio_estado", nullable = false)
    private LocalDateTime fechaCambioEstado;

    @Column(name = "clave_ingreso", nullable = false, length = 20)
    private String claveIngreso;

    @Column(name = "cant_accesos", nullable = false)
    @Builder.Default
    private Integer cantAccesos = 0;

    @Column(name = "estado", nullable = false, length = 30)
    private String estado; // ACTIVO | EN_CURSO | COMPLETADO | INCOMPLETO | SIN_CONTESTAR

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_evaluacion", nullable = false)
    private Evaluacion evaluacion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "nro_candidato", nullable = false)
    private Candidato candidato;

    @OneToOne(mappedBy = "cuestionario", fetch = FetchType.EAGER)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Resultado resultado;
}