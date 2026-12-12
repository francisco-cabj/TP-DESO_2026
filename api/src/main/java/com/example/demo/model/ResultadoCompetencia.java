package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "resultado_competencia")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResultadoCompetencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_resultado_competencia")
    private Long id;

    @Column(name = "puntaje_obtenido", nullable = false)
    private Double puntajeObtenido;

    @Column(name = "cumple_minimo", nullable = false)
    private Boolean cumpleMinimo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_resultado", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Resultado resultado;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_competencia", nullable = false)
    private Competencia competencia;
}