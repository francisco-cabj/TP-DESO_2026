package com.example.demo.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AltaCompetenciaRequestDTO {
    private String codigo;
    private String nombre;
    private String descripcion;
    private String tipo; // TECNICA | ACTITUDINAL
    private String tecnologia;
    private String comportamiento;
}
