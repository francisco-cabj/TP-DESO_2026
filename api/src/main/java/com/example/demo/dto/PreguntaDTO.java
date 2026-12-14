package com.example.demo.dto;

import java.util.List;

import lombok.*;

/**
 * Pregunta con sus opciones.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PreguntaDTO {
    private Long id;
    private String nombre;
    private String enunciado;
    private String descripcion;
    private String tipo;
    private Long idCompetencia;
    private String nombreCompetencia;
    private Long idFactor;
    private String nombreFactor;
    private Long idConjuntoOpciones;
    private String nombreConjuntoOpciones;
    private List<OpcionRespuestaDTO> opciones;
}
