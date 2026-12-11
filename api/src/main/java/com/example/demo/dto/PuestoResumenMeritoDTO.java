package com.example.demo.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PuestoResumenMeritoDTO {
    private String codigo;
    private String nombre;
    private String nombreEmpresa;
    private Integer cantidadEvaluaciones;
    private Integer cantidadCandidatos;
    private Integer cantidadCompletados;
}