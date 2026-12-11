package com.example.demo.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompetenciaDTO {
    private Long id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private String tipo;
    private String tecnologia;
    private String comportamiento;
}
