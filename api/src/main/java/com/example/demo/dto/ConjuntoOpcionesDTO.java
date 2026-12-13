package com.example.demo.dto;

import java.util.List;

import lombok.*;

/**
 * Conjunto de opciones de respuesta que se muestra en el CU 024.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConjuntoOpcionesDTO {
    private Long id;
    private String nombre;
    private String descripcion;
    private List<ItemConjuntoDTO> opciones;
}
