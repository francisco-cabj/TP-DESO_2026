package com.example.demo.dto;

import lombok.*;

/**
 * Opción de una pregunta con su ponderación.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OpcionRespuestaDTO {
    private Long id;
    private String texto;
    private Double puntaje;
    private Integer orden;
}
