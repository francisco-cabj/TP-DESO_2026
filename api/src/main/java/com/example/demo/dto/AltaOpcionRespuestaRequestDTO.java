package com.example.demo.dto;

import java.util.List;

import lombok.*;

/**
 * Datos de entrada del CU 029.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AltaOpcionRespuestaRequestDTO {
    private String nombre;
    private String descripcion;
    private List<ItemConjuntoDTO> opciones;
}
