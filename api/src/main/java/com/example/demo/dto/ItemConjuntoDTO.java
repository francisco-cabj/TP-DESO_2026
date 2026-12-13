package com.example.demo.dto;

import lombok.*;

/**
 * Ítem de un conjunto de opciones (orden de visualización y descripción).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemConjuntoDTO {
    private Integer orden;
    private String descripcion;
}
