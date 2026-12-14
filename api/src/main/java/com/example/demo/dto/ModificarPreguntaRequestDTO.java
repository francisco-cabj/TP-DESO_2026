package com.example.demo.dto;

import java.util.List;

import lombok.*;

/**
 * Datos editables del CU 022. El ID de la pregunta llega por la URL.
 * La competencia, el factor y el tipo se conservan de la pregunta existente.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ModificarPreguntaRequestDTO {
    private String nombre;
    private String enunciado;
    private String descripcion;
    private Long idConjuntoOpciones;
    private List<PonderacionOpcionDTO> ponderaciones;
}
