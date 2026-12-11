package com.example.demo.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompetenciaDTO {
    private Long id;
    private String nombre;
    private String descripcion;
    private String tipo;
}