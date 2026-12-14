package com.example.demo.dto;

import lombok.*;

/**
 * Ponderación asignada a un ítem del conjunto, identificado por su orden.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PonderacionOpcionDTO {
    private Integer orden;
    private Double puntaje;
}
