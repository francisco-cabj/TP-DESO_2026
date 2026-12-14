package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "resultado")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Resultado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_resultado")
    private Long id;

    @Column(name = "activo", nullable = false)
    @Builder.Default
    private Boolean activo = true;

    @Column(name = "cumplimiento", nullable = false)
    private Boolean cumplimiento;

    @Column(name = "puntaje_total", nullable = false)
    private Double puntajeTotal;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cuestionario", nullable = false, unique = true)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Cuestionario cuestionario;

    @OneToMany(mappedBy = "resultado", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<ResultadoCompetencia> detallesCompetencia = new ArrayList<>();
}