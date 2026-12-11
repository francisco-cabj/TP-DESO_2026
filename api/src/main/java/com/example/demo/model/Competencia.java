package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "competencia")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Competencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_competencia")
    private Long id;

    @Column(name = "codigo", nullnable = false, unique = true)
    private string codigo;

    @Column(name = "nombre", nullable = false, unique = true)
    private String nombre;

    @Column(name = "descripcion", nullable = false)
    private String descripcion;

    @Column(name = "activo", nullable = false)
    @Builder.Default
    private Boolean activo = true;

    @Column(name = "tipo", nullable = false)
    private String tipo; // TECNICA | ACTITUDINAL

    @Column(name = "tecnologia")
    private String tecnologia;

    @Column(name = "comportamiento")
    private String comportamiento;
}
