package com.example.demo.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompetenciaRequeridaDTO {
    private Long idCompetencia;
    private String nombreCompetencia;
    private Double puntajeMinimo;
}