package com.example.demo.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DetalleCompetenciaMeritoDTO {
    private Long idCompetencia;
    private String nombreCompetencia;
    private Double puntajeObtenido;
    private Double puntajeMinimo;
    private Boolean cumpleMinimo;
}