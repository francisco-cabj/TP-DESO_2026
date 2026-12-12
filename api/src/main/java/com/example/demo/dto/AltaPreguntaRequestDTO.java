package com.example.demo.dto;

import java.util.List;

import lombok.*;

/**
 * Datos de entrada del CU 021.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AltaPreguntaRequestDTO {
    private Long idCompetencia;
    private Long idFactor;
    private String nombre;
    private String enunciado;
    private String descripcion;
    private String tipo;
    private Long idConjuntoOpciones;
    private List<PonderacionOpcionDTO> ponderaciones;
}
