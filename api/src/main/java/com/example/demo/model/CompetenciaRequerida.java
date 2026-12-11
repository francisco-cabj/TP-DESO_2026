package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "competencia_requerida")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompetenciaRequerida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_competencia_requerida")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "codigo_puesto", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Puesto puesto;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_competencia", nullable = false)
    private Competencia competencia;

    @Column(name = "puntaje_minimo", nullable = false)
    private Double puntajeMinimo;
}