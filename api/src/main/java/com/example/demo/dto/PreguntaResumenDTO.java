package com.example.demo.dto;

import lombok.*;

/** Fila de la grilla de preguntas del CU 020. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PreguntaResumenDTO {
    private Long id;
    private String nombre;
    private String enunciado;
    private String nombreFactor;
    private String nombreCompetencia;
}
