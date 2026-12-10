package com.example.demo.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AltaFactorRequestDTO {
    private String codigo;
    private String nombre;
    private String descripcion;
    private Long idCompetencia;
    private Integer nroOrden;
}