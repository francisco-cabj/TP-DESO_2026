package com.example.demo.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FactorDTO {
    private Long id;
    private String nombre;
    private String descripcion;
    private Integer nroOrden;
    private Long idCompetencia;
    private String nombreCompetencia;
}