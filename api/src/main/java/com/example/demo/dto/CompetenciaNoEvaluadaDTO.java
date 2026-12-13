package com.example.demo.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompetenciaNoEvaluadaDTO {
    private Long idCompetencia;
    private String nombreCompetencia;
    private String motivo;
}
